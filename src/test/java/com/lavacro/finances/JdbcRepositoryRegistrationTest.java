package com.lavacro.finances;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.context.annotation.AnnotatedBeanDefinitionReader;
import org.springframework.context.annotation.ConfigurationClassPostProcessor;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcRepositoryRegistrationTest {

	@Test
	void registersActionSumRepository() {
		var registry = new DefaultListableBeanFactory();
		new AnnotatedBeanDefinitionReader(registry).register(MainApp.class);
		new ConfigurationClassPostProcessor().postProcessBeanDefinitionRegistry(registry);

		assertTrue(registry.containsBeanDefinition("actionSumRepository"));
	}
}