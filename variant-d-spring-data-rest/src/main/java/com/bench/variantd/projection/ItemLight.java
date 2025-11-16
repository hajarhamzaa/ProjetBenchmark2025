package com.bench.variantd.projection;

import com.bench.common.entity.Item;
import org.springframework.data.rest.core.config.Projection;
import java.math.BigDecimal;

@Projection(name = "light", types = Item.class)
public interface ItemLight {
    Long getId();
    String getSku();
    String getName();
    BigDecimal getPrice();
}


