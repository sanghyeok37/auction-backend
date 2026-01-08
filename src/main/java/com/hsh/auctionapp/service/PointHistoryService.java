package com.hsh.auctionapp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hsh.auctionapp.configuration.SettlementProperties;
import com.hsh.auctionapp.dao.MemberDao;
import com.hsh.auctionapp.dao.OrdersDao;
import com.hsh.auctionapp.dao.PointHistoryDao;
import com.hsh.auctionapp.dto.BidDto;
import com.hsh.auctionapp.dto.OrdersDto;
import com.hsh.auctionapp.dto.PointHistoryDto;
import com.hsh.auctionapp.enums.PointHistoryReason;
import com.hsh.auctionapp.helper.AuctionHelper;
import com.hsh.auctionapp.records.SettlementResult;

@Service
public class PointHistoryService {
	
	@Autowired
	private PointHistoryDao pointHistoryDao;
	
	@Autowired
	private MemberDao memberDao;
	
	@Autowired
	private AuctionHelper auctionHelper;
	
	@Autowired
	private SettlementProperties settlementProperties;
	
      //	충전 서비스
	@Transactional
	public void chargePoint(long memberNo, int amount) {
	    if (amount < 1) {
	        throw new IllegalArgumentException("amount must be >= 1");
	    }

	    // 1️⃣ member 테이블 포인트 증가
	    memberDao.increasePoint(memberNo, (long) amount);

	    // 2️⃣ point_history 기록
	    PointHistoryDto dto = new PointHistoryDto();
	    dto.setMemberNo(memberNo);
	    dto.setAmount((long) amount);
	    dto.setType("ADD");
	    dto.setReason("CHARGED"); 
	    pointHistoryDao.insertCharge(dto);
	}

	
	public void lockPointsForBid (BidDto bidDto) {
		memberDao.deductMemberPoint(bidDto.getBidderNo(), bidDto.getAmount());
		
		long pointHistoryNo = pointHistoryDao.sequence();
		PointHistoryDto pointHistoryDto = 
				auctionHelper.createPointHistoryDtoByBid(bidDto, pointHistoryNo, PointHistoryReason.BID_LOCKED);
		
		pointHistoryDao.insert(pointHistoryDto);
	}
	
	public void refundPointsForBid (BidDto bidDto) {
		memberDao.addMemberPoint(bidDto.getBidderNo(), bidDto.getAmount());
		
		long pointHistoryNo = pointHistoryDao.sequence();
		PointHistoryDto pointHistoryDto = 
				auctionHelper.createPointHistoryDtoByBid(bidDto, pointHistoryNo, PointHistoryReason.BID_REFUNDED);
		
		pointHistoryDao.insert(pointHistoryDto);
	}
	
	public void settlePointsForOrder (OrdersDto orderDto) {
		SettlementResult settlementResult = settlementProperties.calculateSettlement(orderDto.getFinalPrice());
		
		memberDao.addMemberPoint(orderDto.getSellerNo(), settlementResult.amount());
		
		long pointHistoryNo = pointHistoryDao.sequence();
		PointHistoryDto pointHistoryDto = 
				auctionHelper.createPointHistoryDtoByOrder(
						orderDto, pointHistoryNo, 
						settlementResult, PointHistoryReason.SETTLEMENT);
		
		pointHistoryDao.insertSettlementHistory(pointHistoryDto);
	}
	
	
	
}
