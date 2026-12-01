package com.ucunav.backend.service;

import com.ucunav.backend.entity.Announcement;
import com.ucunav.backend.exception.NotFoundException;
import com.ucunav.backend.repository.AnnouncementRepository;
import com.ucunav.backend.entity.TargetType;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AnnouncementService {
    private final AnnouncementRepository repository;
    private final ActivityLogService activityLogs;
    public AnnouncementService(AnnouncementRepository repository, ActivityLogService activityLogs) { this.repository = repository; this.activityLogs = activityLogs; }
    public List<Announcement> getAll() { return repository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")); }
    @Transactional
    public Announcement create(Announcement entry) {
        entry.setId(null);
        Announcement saved = repository.save(entry);
        activityLogs.logCurrent("create_announcement", TargetType.announcement, saved.getId(), "Created announcement");
        return saved;
    }
    @Transactional
    public Announcement update(Long id, Announcement updates) {
        Announcement current = repository.findById(id).orElseThrow(() -> new NotFoundException("Announcement not found: " + id));
        current.setTitle(updates.getTitle()); current.setDescription(updates.getDescription());
        current.setEventDate(updates.getEventDate()); current.setImportant(updates.isImportant());
        Announcement saved = repository.save(current);
        activityLogs.logCurrent("update_announcement", TargetType.announcement, id, "Updated announcement");
        return saved;
    }
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) throw new NotFoundException("Announcement not found: " + id);
        repository.deleteById(id);
        activityLogs.logCurrent("delete_announcement", TargetType.announcement, id, "Deleted announcement");
    }
}
