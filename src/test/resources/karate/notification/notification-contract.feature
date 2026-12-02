Feature: Notification API contract

Background:
  * url baseUrl
  * def eventId = 'karate-s10-contract-' + java.util.UUID.randomUUID().toString()

Scenario: Accept the required event fields when recipient details are omitted
  Given path 'api', 'notifications', 'test'
  And request
    """
    {
      "eventId": "#(eventId)",
      "eventType": "KARATE_CONTRACT_TEST",
      "message": "Recipient fields are optional"
    }
    """
  When method post
  Then status 202
  And match response == { status: 'ACCEPTED', eventId: '#(eventId)', message: 'Notification processed locally' }
