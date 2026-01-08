package com.hsh.auctionapp.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hsh.auctionapp.dao.OrdersDao;
import com.hsh.auctionapp.dao.ProductDao;
import com.hsh.auctionapp.dto.BidDto;
import com.hsh.auctionapp.dto.OrdersDto;
import com.hsh.auctionapp.error.TargetNotfoundException;
import com.hsh.auctionapp.helper.AuctionHelper;
import com.hsh.auctionapp.vo.AdminOrderListVO;
import com.hsh.auctionapp.vo.PageVO;

@Service
public class OrderService {

    @Autowired
    private OrdersDao ordersDao;

    @Autowired
    private ProductDao productDao;

    @Autowired
    private AuctionHelper auctionHelper;

     // 경매 종료 시 주문 생성 (배송지 없음, CREATED 상태)
    @Transactional
    public OrdersDto createOrderForWinningBid(BidDto winningBid) {
        long orderNo = ordersDao.sequence();
        Long sellerNo = productDao.findSellerByRegProductNo(winningBid.getProductNo());
        
        if(sellerNo == null)
        	throw new TargetNotfoundException();
        
        OrdersDto ordersDto = 
        		auctionHelper.createOrderDtoByBid(winningBid, orderNo, sellerNo);
        
        ordersDao.insert(ordersDto);
        
        return ordersDto;
    }

    public PageVO<AdminOrderListVO> getAdminOrderList(PageVO<AdminOrderListVO> pageVO) {

        int count = ordersDao.countAdminOrders();
        pageVO.setDataCount(count);

        pageVO.setList(
            ordersDao.selectAdminOrderList(pageVO)
        );

        return pageVO;
    }

}
