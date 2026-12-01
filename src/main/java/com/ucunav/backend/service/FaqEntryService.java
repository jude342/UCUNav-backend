package com.ucunav.backend.service;

import com.ucunav.backend.entity.FaqEntry;
import com.ucunav.backend.exception.NotFoundException;
import com.ucunav.backend.repository.FaqEntryRepository;
import com.ucunav.backend.entity.TargetType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FaqEntryService {

    private final FaqEntryRepository repository;
    private final ActivityLogService activityLogs;

    public FaqEntryService(FaqEntryRepository repository, ActivityLogService activityLogs) {
        this.repository = repository;
        this.activityLogs = activityLogs;
    }

    public List<FaqEntry> getAll() {
        return repository.findAll();
    }

    @Transactional
    public FaqEntry create(FaqEntry entry) {
        entry.setId(null);
        FaqEntry saved = repository.save(entry);
        activityLogs.logCurrent("create_faq", TargetType.faq, saved.getId(), "Created FAQ entry");
        return saved;
    }

    @Transactional
    public FaqEntry update(Long id, FaqEntry updates) {
        FaqEntry existing = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("FAQ entry not found: " + id));
        existing.setQuestion(updates.getQuestion());
        existing.setAnswer(updates.getAnswer());
        FaqEntry saved = repository.save(existing);
        activityLogs.logCurrent("update_faq", TargetType.faq, id, "Updated FAQ entry");
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("FAQ entry not found: " + id);
        }
        repository.deleteById(id);
        activityLogs.logCurrent("delete_faq", TargetType.faq, id, "Deleted FAQ entry");
    }
}
