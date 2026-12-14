package com.vocab.service;

import com.vocab.dto.RootDetailDto;
import com.vocab.dto.RootDto;
import com.vocab.entity.Affix;
import com.vocab.mapper.AffixMapper;
import com.vocab.mapper.RootMapper;
import com.vocab.mapper.RootWordMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RootService {

    private final RootMapper rootMapper;
    private final RootWordMapper rootWordMapper;
    private final AffixMapper affixMapper;

    public RootService(RootMapper rootMapper, RootWordMapper rootWordMapper, AffixMapper affixMapper) {
        this.rootMapper = rootMapper;
        this.rootWordMapper = rootWordMapper;
        this.affixMapper = affixMapper;
    }

    public List<Affix> findAffixes() {
        throw new UnsupportedOperationException("TDD Red: RootService.findAffixes not implemented");
    }

    public Affix findAffix(Long id) {
        throw new UnsupportedOperationException("TDD Red: RootService.findAffix not implemented");
    }

    public List<RootDto> findAll() {
        throw new UnsupportedOperationException("TDD Red: RootService.findAll not implemented");
    }

    public RootDetailDto findOne(Long id) {
        throw new UnsupportedOperationException("TDD Red: RootService.findOne not implemented");
    }
}
