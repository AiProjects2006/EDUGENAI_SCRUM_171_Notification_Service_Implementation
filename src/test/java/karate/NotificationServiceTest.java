package karate;

import com.intuit.karate.junit5.Karate;

class NotificationServiceTest {

    @Karate.Test
    Karate notificationService() {
        return Karate.run("classpath:karate/notification");
    }
}
