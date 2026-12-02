Feature: Notification retrieval

Background:
  * url baseUrl
  * def recipientId = 'karate-s10-retrieval-' + java.util.UUID.randomUUID().toString()

Scenario: Return an empty notification list for a recipient with no notifications
  Given path 'api', 'notifications', recipientId
  When method get
  Then status 200
  And match response == []
