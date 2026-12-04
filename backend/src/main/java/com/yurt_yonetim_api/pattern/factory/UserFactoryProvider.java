package com.yurt_yonetim_api.pattern.factory;

import com.yurt_yonetim_api.exception.BusinessRuleException;
import com.yurt_yonetim_api.model.Role;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class UserFactoryProvider {

    private final Map<Role, UserFactory> factories = new EnumMap<>(Role.class);

    public UserFactoryProvider(List<UserFactory> factoryList) {
        for (UserFactory factory : factoryList) {
            factories.put(factory.supportedRole(), factory);
        }
    }

    public UserFactory getFactory(Role role) {
        UserFactory factory = factories.get(role);
        if (factory == null) {
            throw new BusinessRuleException("No user factory registered for role: " + role);
        }
        return factory;
    }
}