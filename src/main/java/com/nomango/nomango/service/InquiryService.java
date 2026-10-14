package com.nomango.nomango.service;

import com.nomango.nomango.dto.*;
import com.nomango.nomango.entity.*;
import com.nomango.nomango.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InquiryService {
    private final InquiryRepository inquiryRepository;
    private final UserRepository userRepository;

    @Transactional
    public void createInquiry(String email, InquiryRequestDto dto) {
        User user = userRepository.findByEmail(email).orElseThrow();
        inquiryRepository.save(new Inquiry(dto.getTitle(), dto.getContent(), user));
    }

    public List<InquiryResponseDto> getMyInquiries(String email) {
        return inquiryRepository.findByUserEmail(email).stream()
                .map(InquiryResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<InquiryResponseDto> getAllInquiries() {
        return inquiryRepository.findAll().stream()
                .map(InquiryResponseDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public void replyInquiry(Long id, String answer) {
        Inquiry inquiry = inquiryRepository.findById(id).orElseThrow();
        inquiry.addAnswer(answer);
    }
}