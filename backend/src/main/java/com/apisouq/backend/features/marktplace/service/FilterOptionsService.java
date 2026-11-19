package com.apisouq.backend.features.marktplace.service;

import com.apisouq.backend.features.marktplace.dto.FilterOptionsDto;
import com.apisouq.backend.features.marktplace.dto.FilterOptionsDto.Option;
import com.apisouq.backend.features.marktplace.repository.CategoryRepository;
import com.apisouq.backend.features.marktplace.repository.FrameworkRepository;
import com.apisouq.backend.features.marktplace.repository.ProgrammingLanguageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FilterOptionsService {

    private static final Sort BY_NAME = Sort.by(Sort.Direction.ASC, "name");

    private final CategoryRepository categoryRepository;
    private final ProgrammingLanguageRepository languageRepository;
    private final FrameworkRepository frameworkRepository;

    @Transactional(readOnly = true)
    public FilterOptionsDto getFilterOptions() {
        return new FilterOptionsDto(
                categoryRepository.findAll(BY_NAME).stream()
                        .map(c -> new Option(c.getId(), c.getName())).toList(),
                languageRepository.findAll(BY_NAME).stream()
                        .map(l -> new Option(l.getId(), l.getName())).toList(),
                frameworkRepository.findAll(BY_NAME).stream()
                        .map(f -> new Option(f.getId(), f.getName())).toList()
        );
    }
}
