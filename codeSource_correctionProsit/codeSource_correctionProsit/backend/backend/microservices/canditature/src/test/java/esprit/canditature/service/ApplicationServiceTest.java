package esprit.canditature.service;

import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private CandidatClient candidatClient;

    @Mock
    private JobClient jobClient;

    @InjectMocks
    private ApplicationService applicationService;

    @Test
    void createUsesTodayWhenApplicationDateIsOmitted() {
        when(jobClient.findById(2L)).thenReturn(new JobResponse(2L, "Developer", "Java", true, null, null));
        when(applicationRepository.saveAndFlush(any(Application.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        applicationService.create(new CandidatureRequest(1L, 2L, "Experienced developer", null));

        ArgumentCaptor<Application> captor = ArgumentCaptor.forClass(Application.class);
        verify(applicationRepository).saveAndFlush(captor.capture());
        assertEquals(1L, captor.getValue().getCandidateId());
        assertEquals(2L, captor.getValue().getJobId());
        assertEquals(LocalDate.now(), captor.getValue().getApplicationDate());
    }

    @Test
    void createRejectsFutureApplicationDate() {
        CandidatureRequest request = new CandidatureRequest(
                1L, 2L, "Experienced developer", LocalDate.now().plusDays(1));

        assertThrows(BadRequestException.class, () -> applicationService.create(request));

        verify(candidatClient, never()).findById(any());
        verify(jobClient, never()).findById(any());
        verify(applicationRepository, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsUnavailableJob() {
        when(jobClient.findById(2L)).thenReturn(new JobResponse(2L, "Developer", "Java", false, null, null));

        assertThrows(ConflictException.class, () ->
                applicationService.create(new CandidatureRequest(1L, 2L, "Experienced developer", null)));

        verify(applicationRepository, never()).saveAndFlush(any());
    }

    @Test
    void createRejectsDuplicateCandidateAndJobPair() {
        when(jobClient.findById(2L)).thenReturn(new JobResponse(2L, "Developer", "Java", true, null, null));
        when(applicationRepository.findByCandidateIdAndJobId(1L, 2L))
                .thenReturn(Optional.of(new Application(1L, 2L, "Already applied", LocalDate.now())));

        assertThrows(ConflictException.class, () ->
                applicationService.create(new CandidatureRequest(1L, 2L, "Experienced developer", null)));

        verify(applicationRepository, never()).saveAndFlush(any());
    }
}
