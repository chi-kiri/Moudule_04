package com.example.pharmacyservice;

import com.example.pharmacyservice.dto.MedicineResponse;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;
import static org.assertj.core.api.Assertions.assertThat;

class MedicineSerializationTest {
    @Test
    void responseSurvivesRedisDefaultSerialization() {
        var medicine = new MedicineResponse(1L, "Paracetamol 500mg", "Viên", new BigDecimal("2000.00"));
        var serializer = new JdkSerializationRedisSerializer();
        assertThat(serializer.deserialize(serializer.serialize(medicine))).isEqualTo(medicine);
    }
}
