package esprit.canditature.service;

import esprit.canditature.dto.ApplicationUpdateRequest;
import esprit.canditature.dto.Candidate;
import esprit.canditature.dto.CandidatureRequest;
import esprit.canditature.dto.CandidatureResponse;
import esprit.canditature.dto.JobResponse;
import esprit.canditature.entity.Application;
import esprit.canditature.exception.BadRequestException;
import esprit.canditature.exception.ConflictException;
import esprit.canditature.exception.ResourceNotFoundException;
import esprit.canditature.feignClient.CandidatClient;
import esprit.canditature.feignClient.JobClient;
import esprit.canditature.repository.ApplicationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final CandidatClient candidatClient;
    private final JobClient jobClient;

    public ApplicationService(ApplicationRepository applicationRepository,
                              CandidatClient candidatClient,
                              JobClient jobClient) {
        this.applicationRepository = applicationRepository;
        this.candidatClient = candidatClient;
        this.jobClient = jobClient;
    }

    public List<CandidatureResponse> findAll(Long candidateId, Long jobId) {
        List<Application> applications;
        if (candidateId != null && jobId != null) {
            applications = applicationRepository.findByCandidateIdAndJobId(candidateId, jobId)
                    .map(List::of)
                    .orElseGet(List::of);
        } else if (candidateId != null) {
            applications = applicationRepository.findByCandidateId(candidateId);
        } else if (jobId != null) {
            applications = applicationRepository.findByJobId(jobId);
        } else {
            applications = applicationRepository.findAll();
        }
        return applications.stream().map(this::toEnrichedResponse).toList();
    }

    public CandidatureResponse findById(Long id) {
        Application application = getApplication(id);
        return toEnrichedResponse(application);
    }

    public CandidatureResponse create(CandidatureRequest request) {
        LocalDate applicationDate = request.applicationDate() == null
                ? LocalDate.now()
                : request.applicationDate();
        validateApplicationDate(applicationDate);

        Candidate candidate = candidatClient.findById(request.candidateId());
        JobResponse job = jobClient.findById(request.jobId());
        if (!Boolean.TRUE.equals(job.available())) {
            throw new ConflictException("This job is no longer available.");
        }
        if (applicationRepository.findByCandidateIdAndJobId(request.candidateId(), request.jobId()).isPresent()) {
            throw new ConflictException("This candidate has already applied for this job.");
        }

        Application application = new Application(
                request.candidateId(), request.jobId(), request.motivation(), applicationDate);
        try {
            return toResponse(applicationRepository.saveAndFlush(application), candidate, job);
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("This candidate has already applied for this job.");
        }
    }

    public CandidatureResponse update(Long id, ApplicationUpdateRequest request) {
        if (request.motivation() == null && request.applicationDate() == null) {
            throw new BadRequestException("Provide at least a motivation or an applicationDate to update.");
        }
        if (request.motivation() != null && request.motivation().isBlank()) {
            throw new BadRequestException("motivation cannot be blank.");
        }
        if (request.applicationDate() != null) {
            validateApplicationDate(request.applicationDate());
        }

        Application application = getApplication(id);
        if (request.motivation() != null) {
            application.setMotivation(request.motivation());
        }
        if (request.applicationDate() != null) {
            application.setApplicationDate(request.applicationDate());
        }
        Application updated = applicationRepository.save(application);
        return toResponse(updated,
                candidatClient.findById(updated.getCandidateId()),
                jobClient.findById(updated.getJobId()));
    }

    public void delete(Long id) {
        applicationRepository.delete(getApplication(id));
    }

    private Application getApplication(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application " + id + " was not found."));
    }

    private void validateApplicationDate(LocalDate date) {
        if (date.isAfter(LocalDate.now())) {
            throw new BadRequestException("applicationDate cannot be in the future.");
        }
    }

    private CandidatureResponse toEnrichedResponse(Application application) {
        return toResponse(application,
                candidatClient.findById(application.getCandidateId()),
                jobClient.findById(application.getJobId()));
    }

    private CandidatureResponse toResponse(Application application, Candidate candidate, JobResponse job) {
        return new CandidatureResponse(
                application.getId(),
                application.getMotivation(),
                application.getApplicationDate(),
                candidate,
                job
        );
    }
}
