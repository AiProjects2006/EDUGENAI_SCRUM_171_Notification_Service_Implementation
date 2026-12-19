Feature: Notification request validation

Background:
  * url baseUrl

Scenario: Reject an empty notification object
  Given path 'api', 'notifications', 'test'
  And request {}
  When method post
  Then status 400
  And match response == { status: 'ERROR', message: 'eventType and message are required' }

Scenario: Reject a notification without eventType
  Given path 'api', 'notifications', 'test'
  And request { message: 'A test notification' }
  When method post
  Then status 400
  And match response.status == 'ERROR'

Scenario: Reject a notification without message
  Given path 'api', 'notifications', 'test'
  And request { eventType: 'KARATE_TEST' }
  When method post
  Then status 400
  And match response.status == 'ERROR'

Scenario: Reject blank required fields
  Given path 'api', 'notifications', 'test'
  And request { eventType: ' ', message: ' ' }
  When method post
  Then status 400
  And match response == { status: 'ERROR', message: 'eventType and message are required' }
