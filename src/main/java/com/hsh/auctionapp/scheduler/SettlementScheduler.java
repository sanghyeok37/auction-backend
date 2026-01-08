package com.hsh.auctionapp.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.hsh.auctionapp.service.SettlementScheduleService;

import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;

@Slf4j
@Component
public class SettlementScheduler {
	
	@Autowired
	private SettlementScheduleService settlementScheduleService;
	
//	@Scheduled(cron = "0 */10 * * * *")
	@Scheduled(cron = "0 * * * * *")
	@SchedulerLock(
	    name = "settlementScheduler",
	    lockAtLeastFor = "PT30S",
	    lockAtMostFor  = "PT5M"
	)
	public void runSettlement() {
		log.debug("[SCHEDULER] settlement check");
	    settlementScheduleService.processSettlementTargets();
	}
}
