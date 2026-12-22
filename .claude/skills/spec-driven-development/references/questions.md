# Questions a spec must answer
Skip a question only when it cannot apply. Sources: `docs/memory/research/api-spec-gaps.md`.

## REST: for each endpoint
1. **Object access.** For every id in the path or body, what proves the caller may use that object? Being logged in is not enough. Does an outsider get 403 or 404?
2. **Fields.** Which fields may the client set? Role, owner and sender come from the server. Which fields must this caller not see, such as another user's email?
3. **Limits.** What is the maximum length of each text, the maximum and default page size, the maximum number of items?
4. **PATCH.** A missing field stays unchanged. Does an explicit `null` clear the field or return 400? A plain record cannot tell the two apart.
5. **Same value.** Do letter case and surrounding spaces count? May `a@x.io` and `A@x.io` both register?
6. **At the same time.** Two identical creates: the UNIQUE constraint must end in 409, not 500. Two edits of one row: does the last one win, or does the second get 409 (`@Version`)?
7. **Sent twice.** If the client retries the same POST, does it get a duplicate, the existing object or 409?
8. **Delete.** Hard or soft? What is removed with it, and what still points to it?
9. **Lists.** Which order, which paging, and what does an empty result return?
10. **Errors.** Does a message reveal something it should not, such as which emails have an account?

## Data: for each migration
1. What value do existing rows get for a new column?
2. Which rules does the database enforce (UNIQUE, CHECK, foreign key), and which does only the service check?
3. Which query needs an index?

## Events: for each event sent or received
1. **Contract.** What happened (past tense, such as `MemberJoined`), which fields, who consumes it? Write it in `CONTRACTS.md`.
2. **Sending.** The event must not go out if the transaction rolls back. If the broker is down, may the event be lost, or is it stored first and sent later (outbox)?
3. **Twice.** Delivery can repeat. How does the consumer recognise an event it has already handled, and is that saved in the same transaction as its work?
4. **Failure.** By default Artemis redelivers up to 10 times without a delay, then removes the message if no dead-letter address is set. Which delay and dead-letter address apply?
5. **Order.** What happens if two events arrive in the wrong order?
6. **Change.** Can a field be added later without breaking consumers? They ignore fields they do not know.
7. **Test.** How is it tested without the shared course broker?
