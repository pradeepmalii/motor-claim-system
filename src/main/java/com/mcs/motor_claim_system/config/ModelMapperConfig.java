package com.mcs.motor_claim_system.config;

import com.mcs.motor_claim_system.claim.dto.request.CreateClaimRequest;
import com.mcs.motor_claim_system.claim.entity.Claim;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper(){

        ModelMapper modelMapper = new ModelMapper();

        modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT);

        return new ModelMapper();
    }
}
