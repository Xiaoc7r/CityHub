package com.hmdp.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.hmdp.dto.ScrollResult;
import com.hmdp.dto.UserDTO;
import com.hmdp.entity.Blog;
import com.hmdp.utils.UserHolder;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.DefaultTypedTuple;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.RETURNS_SELF;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

class BlogFeedCursorTest {

    @Test
    @SuppressWarnings("unchecked")
    void carriesOffsetWhenNextPageEndsAtTheSameTimestamp() {
        BlogServiceImpl service = spy(new BlogServiceImpl());
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ZSetOperations<String, String> sortedSet = mock(ZSetOperations.class);
        QueryChainWrapper<Blog> query = mock(QueryChainWrapper.class, RETURNS_SELF);
        ReflectionTestUtils.setField(service, "stringRedisTemplate", redis);
        when(redis.opsForZSet()).thenReturn(sortedSet);
        when(sortedSet.reverseRangeByScoreWithScores("feed:7", 0, 100, 2, 2))
                .thenReturn(new LinkedHashSet<>(Arrays.asList(
                        new DefaultTypedTuple<>("12", 100d),
                        new DefaultTypedTuple<>("11", 100d))));
        doReturn(query).when(service).query();
        when(query.list()).thenReturn(Collections.emptyList());

        UserDTO user = new UserDTO();
        user.setId(7L);
        UserHolder.saveUser(user);
        try {
            ScrollResult result = (ScrollResult) service.quertBlogOfFollow(100L, 2).getData();
            assertEquals(Long.valueOf(100), result.getMinTime());
            assertEquals(Integer.valueOf(4), result.getOffset());
        } finally {
            UserHolder.removeUser();
        }
    }

    @Test
    void rejectsNegativeCursorBeforeAccessingRedis() {
        BlogServiceImpl service = new BlogServiceImpl();
        assertFalse(service.quertBlogOfFollow(100L, -1).getSuccess());
    }
}
