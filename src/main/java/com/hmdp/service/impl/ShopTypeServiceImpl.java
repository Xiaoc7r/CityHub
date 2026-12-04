package com.hmdp.service.impl;

import cn.hutool.json.JSONUtil;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.utils.RedisConstants;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result querySort() {
        // The original key stores a Redis list. Use a different key for the JSON value.
        String key = RedisConstants.SHOP_TYPE_KEY + "v2";
        String cached = stringRedisTemplate.opsForValue().get(key);
        if (cached != null) {
            return Result.ok(JSONUtil.toList(cached, ShopType.class));
        }

        List<ShopType> shopTypes = query().orderByAsc("sort", "id").list();
        if (shopTypes.isEmpty()) {
            return Result.fail("没有分类数据");
        }
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(shopTypes),
                RedisConstants.SHOP_TYPE_LONG, TimeUnit.MINUTES);
        return Result.ok(shopTypes);
    }
}
