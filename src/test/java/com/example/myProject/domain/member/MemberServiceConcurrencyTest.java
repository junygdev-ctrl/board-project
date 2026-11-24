package com.example.myProject.domain.member;

import com.example.myProject.domain.member.dto.MemberCreateDto;
import com.example.myProject.domain.member.exception.DuplicateUsernameException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class MemberServiceConcurrencyTest {

    private static final int THREAD_COUNT = 10;
    private static final String SAME_USERNAME = "race123";

    @Autowired
    private MemberService memberService;

    @Autowired
    private MemberRepository memberRepository;

    @AfterEach
    void tearDown() {
        memberRepository.deleteAll();
    }

    @Test
    @DisplayName("같은 username으로 동시에 가입을 시도하면 한 건만 저장되고 나머지는 DuplicateUsernameException이 발생한다")
    void createMember_concurrentSameUsername_savesOnlyOne() throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch ready = new CountDownLatch(THREAD_COUNT);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(THREAD_COUNT);

        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger duplicateCount = new AtomicInteger();
        List<Throwable> unexpected = new CopyOnWriteArrayList<>();

        for (int i = 0; i < THREAD_COUNT; i++) {
            MemberCreateDto request = new MemberCreateDto("user" + i, SAME_USERNAME, "password1234!");
            executor.submit(() -> {
                ready.countDown();
                try {
                    start.await();
                    memberService.createMember(request);
                    successCount.incrementAndGet();
                } catch (DuplicateUsernameException e) {
                    duplicateCount.incrementAndGet();
                } catch (Throwable e) {
                    unexpected.add(e);
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await();
        start.countDown();
        boolean finished = done.await(30, TimeUnit.SECONDS);
        executor.shutdownNow();

        assertThat(finished).isTrue();
        assertThat(unexpected).isEmpty();
        assertThat(successCount.get()).isEqualTo(1);
        assertThat(duplicateCount.get()).isEqualTo(THREAD_COUNT - 1);
        assertThat(memberRepository.findAll())
                .filteredOn(member -> SAME_USERNAME.equals(member.getUsername()))
                .hasSize(1);
    }
}
