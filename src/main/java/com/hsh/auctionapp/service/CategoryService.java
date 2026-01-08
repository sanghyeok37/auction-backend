package com.hsh.auctionapp.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hsh.auctionapp.dao.CategoryDao;
import com.hsh.auctionapp.dto.CategoryDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryDao categoryDao;

    public List<CategoryDto> list() {
        return categoryDao.selectList();
    }

    public List<CategoryDto> top() {
        return categoryDao.selectTopList();
    }

    public List<CategoryDto> children(long parentCode) {
        return categoryDao.selectListByParent(parentCode);
    }
}
