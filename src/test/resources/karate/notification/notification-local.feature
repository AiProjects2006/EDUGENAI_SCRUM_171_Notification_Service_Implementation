Feature: Local notification endpoint

Background:
  * url baseUrl

Scenario: Return the local endpoint validation error for incomplete input
  Given path 'api', 'notifications', 'test'
  And request { eventType: 'KARATE_LOCAL_TEST' }
  When method post
  Then status 400
  And match response == { status: 'ERROR', message: 'eventType and message are required' }
