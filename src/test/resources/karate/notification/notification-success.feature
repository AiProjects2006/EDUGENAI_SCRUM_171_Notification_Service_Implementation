Feature: Successful local notification submission

Background:
  * url baseUrl
  * def eventId = 'karate-s10-success-' + java.util.UUID.randomUUID().toString()
  * def recipientId = 'karate-s10-success-' + java.util.UUID.randomUUID().toString()

Scenario: Accept a valid notification without sending email
  Given path 'api', 'notifications', 'test'
  And request
    """
    {
      "eventId": "#(eventId)",
      "eventType": "KARATE_TEST",
      "recipientId": "#(recipientId)",
      "subject": "Karate API test",
      "message": "Controlled notification test"
    }
    """
  When method post
  Then status 202
  And match response == { status: 'ACCEPTED', eventId: '#(eventId)', message: 'Notification processed locally' }
