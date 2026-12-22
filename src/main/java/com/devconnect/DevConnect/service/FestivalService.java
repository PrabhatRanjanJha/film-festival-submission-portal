package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.Dtos.*;
import com.devconnect.DevConnect.exception.ApiException;
import com.devconnect.DevConnect.model.Festival;
import com.devconnect.DevConnect.repository.FestivalRepository;
import com.devconnect.DevConnect.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class FestivalService {
    private final FestivalRepository festivals;
    private final CurrentUser currentUser;

    public FestivalService(FestivalRepository festivals, CurrentUser currentUser) {
        this.festivals = festivals;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<FestivalResponse> list() {
        return festivals.findAll().stream().map(FestivalResponse::of).toList();
    }

    public FestivalResponse create(FestivalRequest r) {
        return FestivalResponse.of(festivals.save(
                new Festival(r.name(), r.submissionDeadline(), currentUser.get())));
    }

    public FestivalResponse update(Long id, FestivalRequest r) {
        Festival f = owned(id);
        f.update(r.name(), r.submissionDeadline());
        return FestivalResponse.of(f);
    }

    /** The festival, only if the current organizer owns it. */
    public Festival owned(Long id) {
        Festival f = festivals.findById(id).orElseThrow(() -> ApiException.notFound("Festival"));
        if (!f.getOrganizer().getId().equals(currentUser.get().getId())) throw ApiException.forbidden();
        return f;
    }
}