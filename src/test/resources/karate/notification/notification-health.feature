Feature: Notification service health

Background:
  * url baseUrl

Scenario: Report the actual service health response
  Given path 'health'
  When method get
  Then status 200
  And match response == { status: 'UP', service: 'notification-service' }
