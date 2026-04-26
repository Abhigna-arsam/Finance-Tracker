package com.financetracker.service;

import com.financetracker.dto.IncomeDto;
import com.financetracker.entity.Income;
import com.financetracker.entity.User;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.exception.UnauthorizedException;
import com.financetracker.repository.IncomeRepository;
import com.financetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class IncomeService {

    @Autowired private IncomeRepository incomeRepository;
    @Autowired private UserRepository userRepository;

    @Transactional
    public IncomeDto.Response addIncome(Long userId, IncomeDto.Request request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Income income = Income.builder()
                .amount(request.getAmount())
                .source(request.getSource())
                .date(request.getDate())
                .description(request.getDescription())
                .user(user)
                .build();

        Income saved = incomeRepository.save(income);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<IncomeDto.Response> getAllIncomes(Long userId) {
        return incomeRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteIncome(Long incomeId, Long userId) {
        if (!incomeRepository.existsByIdAndUserId(incomeId, userId)) {
            throw new UnauthorizedException("You do not have permission to delete this income");
        }
        incomeRepository.deleteById(incomeId);
    }

    @Transactional(readOnly = true)
    public List<Income> getIncomeEntities(Long userId) {
        return incomeRepository.findByUserIdOrderByDateDesc(userId);
    }

    public IncomeDto.Response mapToResponse(Income income) {
        return IncomeDto.Response.builder()
                .id(income.getId())
                .amount(income.getAmount())
                .source(income.getSource())
                .date(income.getDate())
                .description(income.getDescription())
                .createdAt(income.getCreatedAt())
                .build();
    }
}
