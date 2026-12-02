Feature: Negative notification API requests

Background:
  * url baseUrl

Scenario: Reject malformed JSON
  Given path 'api', 'notifications', 'test'
  And header Content-Type = 'application/json'
  And request '{ invalid json'
  When method post
  Then status 400

Scenario: Reject a non-numeric notification id
  Given path 'api', 'notifications', 'not-a-number', 'read'
  And param recipientId = 'karate-s10-unknown-recipient'
  When method patch
  Then status 400
