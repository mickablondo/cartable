package dev.mickablondo.cartable.course.internal.importing;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(CourseUploadProperties.class)
class CourseUploadConfiguration {
}
