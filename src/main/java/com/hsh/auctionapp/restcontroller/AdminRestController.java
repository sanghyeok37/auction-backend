package com.hsh.auctionapp.restcontroller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.jaxb.SpringDataJaxb.OrderDto;
import org.springframework.web.bind.annotation.*;

import com.hsh.auctionapp.dao.MemberDao;
import com.hsh.auctionapp.dao.PointHistoryDao;
import com.hsh.auctionapp.dao.WithdrawDao;
import com.hsh.auctionapp.dto.MemberDto;
import com.hsh.auctionapp.dto.OrdersDto;
import com.hsh.auctionapp.dto.PointWithdrawDto;
import com.hsh.auctionapp.error.TargetNotfoundException;
import com.hsh.auctionapp.error.UnauthorizationException;
import com.hsh.auctionapp.service.MemberService;
import com.hsh.auctionapp.service.OrderService;
import com.hsh.auctionapp.service.TokenService;
import com.hsh.auctionapp.service.WithdrawService;
import com.hsh.auctionapp.vo.AdminOrderListVO;
import com.hsh.auctionapp.vo.PageVO;
import com.hsh.auctionapp.vo.PointChargeHistoryVO;
import com.hsh.auctionapp.vo.TokenVO;
import com.hsh.auctionapp.vo.WithdrawRejectRequestVO;
import com.hsh.auctionapp.vo.member.MemberBidHistoryVO;
import com.hsh.auctionapp.vo.member.MemberListVO;

@RestController
@RequestMapping("/admin")
public class AdminRestController {

	@Autowired
	private TokenService tokenService;
	@Autowired
	private MemberDao memberDao;
	@Autowired
	private MemberService memberService;
	@Autowired
	private PointHistoryDao pointHistoryDao;
	@Autowired
	private WithdrawDao withdrawDao;
	@Autowired
	private WithdrawService withdrawService;
	@Autowired
	private OrderService orderService;


	private void adminOnly(String bearerToken) {
		TokenVO tokenVO = tokenService.parse(bearerToken);

		if (tokenVO == null || !"ADMIN".equalsIgnoreCase(tokenVO.getLoginLevel())) {
			throw new UnauthorizationException("admin only");
		}
	}

	@GetMapping("/members/detail/{memberNo}")
	public MemberDto adminDetail(@PathVariable Long memberNo, @RequestHeader("Authorization") String bearerToken) {
		adminOnly(bearerToken);

		MemberDto dto = memberDao.selectOneByMemberNo(memberNo);
		if (dto == null)
			throw new TargetNotfoundException("대상 회원이 없습니다.");
		return dto;
	}

	@GetMapping("/members/{memberNo}/bid/history")
	public List<MemberBidHistoryVO> memberBidHistory(@RequestHeader("Authorization") String bearerToken,
			@PathVariable long memberNo) {
		adminOnly(bearerToken);
		return pointHistoryDao.listMemberBidHistory(memberNo);
	}

	@GetMapping("/members/{memberNo}/point/charge")
	public List<PointChargeHistoryVO> memberPointChargeHistory(@RequestHeader("Authorization") String bearerToken,
			@PathVariable long memberNo) {
		adminOnly(bearerToken);
		return pointHistoryDao.listChargeHistoryByMember(memberNo);
	}

	@GetMapping("/members")
	public PageVO<MemberListVO> memberList(@RequestHeader("Authorization") String bearerToken,
			@ModelAttribute PageVO<MemberListVO> vo) {
		adminOnly(bearerToken);
		
		return memberService.getMemberList(vo);
	}

	@GetMapping("/members/list")
	public List<MemberListVO> legacyList(@RequestHeader("Authorization") String bearerToken,
			@RequestParam(required = false) String type, @RequestParam(required = false) String keyword) {
		adminOnly(bearerToken);

		PageVO<MemberListVO> vo = new PageVO<>();
		vo.setPage(1);
		vo.setSize(5);
		vo.setType(type);
		vo.setKeyword(keyword);

		return memberService.getMemberList(vo).getList();
	}
	// 환전 요청 목록 (페이지네이션)
	@GetMapping("/withdraw")
	public PageVO<PointWithdrawDto> withdrawList(
	        @RequestHeader("Authorization") String bearerToken,
	        @ModelAttribute PageVO<PointWithdrawDto> vo,
	        @RequestParam(required = false, defaultValue = "REQUEST") String status
	) {
	    adminOnly(bearerToken);

	    if (vo.getSize() == 0) vo.setSize(10);

	    int count = withdrawDao.countByStatus(status);
	    vo.setDataCount(count);

	    List<PointWithdrawDto> list = withdrawDao.listByStatusPaging(vo, status);
	    vo.setList(list);

	    return vo;
	}



	// 환전 승인
	@PostMapping("/withdraw/{withdrawNo}/approve")
	public void withdrawApprove(
	        @RequestHeader("Authorization") String bearerToken,
	        @PathVariable long withdrawNo
	) {
	    adminOnly(bearerToken);
	    TokenVO tokenVO = tokenService.parse(bearerToken);
	    withdrawService.approve(withdrawNo, tokenVO.getMemberNo());
	}

	// 환전 반려
	@PostMapping("/withdraw/{withdrawNo}/reject")
	public void withdrawReject(
	        @RequestHeader("Authorization") String bearerToken,
	        @PathVariable long withdrawNo,
	        @RequestBody WithdrawRejectRequestVO req
	) {
	    adminOnly(bearerToken);
	    TokenVO tokenVO = tokenService.parse(bearerToken);
	    withdrawService.reject(
	        withdrawNo,
	        tokenVO.getMemberNo(),
	        req.getRejectReason()
	    );
	}

	// 주문 처리
	@GetMapping("/orders")
	public PageVO<AdminOrderListVO> adminOrders(PageVO<AdminOrderListVO> pageVO) {
	    return orderService.getAdminOrderList(pageVO);
	}
	

}
