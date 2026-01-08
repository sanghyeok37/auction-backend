package com.hsh.auctionapp.dao;

import org.apache.ibatis.session.SqlSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.hsh.auctionapp.dto.TokenDto;



@Repository
public class TokenDao {
@Autowired
private SqlSession sqlSession;

public void insert(TokenDto tokenDto) {
	sqlSession.insert("Token.insert", tokenDto);
}

public TokenDto selectOne(TokenDto tokenDto) {
	return sqlSession.selectOne("Token.detail", tokenDto);
}

public boolean delete(Long tokenNo) {
	return sqlSession.delete("Token.delete", tokenNo) > 0;
}
public boolean deleteByTarget(String targetId) {
	return sqlSession.delete("Token.deleteByTarget", targetId) > 0;
}
	
}
