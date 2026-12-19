Feature: Notification API error handling

Background:
  * url baseUrl

Scenario: Return not found when a notification does not belong to the recipient
  Given path 'api', 'notifications', '9223372036854775807', 'read'
  And param recipientId = 'karate-s10-missing-recipient'
  When method patch
  Then status 404
