package com.magic.backend.common.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.RedisTemplate;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RedisServiceTest {

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @InjectMocks
    private RedisService redisService;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void testSet_Success() {
        redisService.set("key1", "value1");
        verify(valueOperations).set("key1", "value1");
    }

    @Test
    void testSetWithTtl_Success() {
        redisService.set("key2", "value2", 10);
        verify(valueOperations).set("key2", "value2", 10, TimeUnit.SECONDS);
    }

    @Test
    void testGet_Success() {
        when(valueOperations.get("key3")).thenReturn("value3");
        Object result = redisService.get("key3");
        assertEquals("value3", result);
    }

    @Test
    void testDelete_Success() {
        redisService.delete("key4");
        verify(redisTemplate).delete("key4");
    }

    @Test
    void testHasKey_Success() {
        when(redisTemplate.hasKey("key5")).thenReturn(true);
        boolean result = redisService.hasKey("key5");
        assertTrue(result);
    }
}
