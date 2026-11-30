# Calculator Protocol

## 1. Overview

The Calculator protocol lets a client use a calculator that runs on a server.  
The client sends operations
(add, subtract, multiply, divide, square, square root, store and recall memory),
and the server answers with the new total.


Each client has its own calculator on the server, consisting of a total
and memory slots to store totals and reuse them later.


Several clients can be connected at the same time.  
When a client connects, it receives a unique identifier (**UID**)
and sends this UID with every message.

## 2. Transport protocol

- The protocol uses TCP.  
    Since every operation changes the stored total, loosing a message or receiving two 
    messages in the wrong order would give a wrong result.
- The server listens on **port 5000**.

- Messages are encoded in **UTF-8** and consist of a single line, ending with a newline character `\n`.
- Keywords are in capital & case-sensitive.
- Numbers are decimal and written with a dot `.` as decimal separator, with an optional minus sign.
- The client speaks first with `0 JOIN`. `0` meaning "new client". 
  - The server then replies with a new UID assigned to the client. Every following message starts with this UID.
  - Every message receives exactly one response.
- To a valid message sent at the wrong time (before JOIN, a second JOIN, 
 or a UID that is not the one given to this connection), it answers `ERROR -2 <total>`. 
 In both cases the total is unchanged and the connection stays open.
- On an unknown, incomplete or invalid message, the server answers `ERROR -1 <total>`.
- In every error case, `<total>` is the client's current total which remains unchanged by the error. 
 If the client has not joined yet it is `0`.
- The client leaves by sending `QUIT`. The server replies `BYE` and closes the connection. 
 If a client closes the connection without `QUIT`, the server closes and deletes client data.


## 3. Messages
All messages from the client follow this pattern:

`<uid> <COMMAND> [REM] [<value>]`

### To join the server
The client registers and asks for a UID.
#### Request :
 ```sh
 0 JOIN
 ```

#### Response :

Successful server response :  `UID <uid>`
    : the client has joined. `uid` is a positive integer, unique among the connected clients. 
    
Unsuccessful server response : 
- `ERROR -1 <total>` : UID not 0, or too many parts to the message.
- `ERROR -2 <total>` : this client has already joined.



### Add, subtract, multiply, divide

The client applies an operation with a number to the total.

#### Request :
```sh
<uid> ADD <x>
<uid> SUB <x>
<uid> MULT <x>
<uid> DIV <x>
```
- `uid`: the client's UID.
- `x`: a number.

#### Response :

Successful server response : 
    : - `TOTAL <total>` the new total.

Unsuccessful server response : 
    : - `ERROR 1 <total>` DIV with x = 0. The total is unchanged.

### Use a value from memory

The client applies an operation with the value stored in a memory slot, instead of a number.

#### Request :
```sh
<uid> ADD REM [<slot>]
<uid> SUB REM [<slot>]
<uid> MULT REM [<slot>]
<uid> DIV REM [<slot>]
```
- `uid`: the client's UID.
- `slot`: the memory slot, an integer ≥ 0. Optional, it is 0 by default.

#### Response :

Successful server response :
    : - `TOTAL <total>`: The new total.

Unsuccessful server response :
  : - `ERROR -1 <total>` : Invalid slot number.
  : - `ERROR 2 <total>`: The slot is empty. The total is unchanged.
  : - `ERROR 1 <total>`: DIV REM on a slot that contains 0. The total is unchanged.

### Square and square root

The client squares the total or takes the square root of the total.

#### Request :
```sh
<uid> SQR
<uid> SRT
```

#### Response :

Successful server response :
: - `TOTAL <total>`: the new total.

Unsuccessful server response :
: - `ERROR 3 <total>`: `SRT` on a negative total. Total remains unchanged.

### Store the total in memory

The client stores the current total in a memory slot. The previous value, if any, is replaced.

#### Request :
```sh
<uid> MEM [<slot>]
```
- `slot` : The memory slot. A non-negative integer, optional (it is 0 by default).

#### Response :

Successful server response :
: - `TOTAL <total>`: the total unchanged.

Unsuccessful server response :
: - `ERROR -1 <total>`: `slot` is not a non-negative integer. Total remains unchanged.

### Cancel & Reset

`CNCL` sets the total to 0. 
`RST` sets the total to 0 and empties all memory slots.

#### Request :
```sh
<uid> CNCL
<uid> RST
```


#### Response :

Successful server response :
    :- `TOTAL 0.0`


### Quit
The client ends its session.
#### Request :
```sh
<uid> QUIT
```

#### Response :

Successful server response :
:- `BYE` : The server deletes the clients total and memory, then closes the connection.

### Unknow or invalid message
The server answers an error to any message it cannot serve.

#### Response :

:- `ERROR -1 <total>` : The message is unknown, or a parameter is missing or invalid.
:- `ERROR -2 <total>` : The message is valid, but sent at the wrong time : Either the client has not
 joined yet, or has already joined (second `JOIN`), or used a `UID` that is not its own.

The total is unchanged and the connection remains open.

## Error codes
| Code	| Meaning |
|-------|---------|
|`-1` |	Unknown message, or missing/invalid parameter |
|`-2`	| Message sent at the wrong time, or wrong UID|
|`1`	| Division by zero |
| `2`	| Empty memory slot |
| `3`	| Square root of a negative number |


## 4. Examples
### Functional example

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    C->>S: open connection
    C->>S: 0 JOIN
    S-->>C: UID 7
    C->>S: 7 ADD 10
    S-->>C: TOTAL 10.0
    C->>S: 7 MULT 2.5
    S-->>C: TOTAL 25.0
    C->>S: 7 MEM 1
    S-->>C: TOTAL 25.0
    C->>S: 7 SRT
    S-->>C: TOTAL 5.0
    C->>S: 7 ADD REM 1
    S-->>C: TOTAL 30.0
    C->>S: 7 QUIT
    S-->>C: BYE
    Note over S: deletes client 7
    S->>C: close connection
```

### Two clients at the same time

Each client has its own total.

```mermaid
sequenceDiagram
    participant C1 as Client 1
    participant S as Server
    participant C2 as Client 2
    C1->>S: 0 JOIN
    S-->>C1: UID 1
    C2->>S: 0 JOIN
    S-->>C2: UID 2
    C1->>S: 1 ADD 5
    S-->>C1: TOTAL 5.0
    C2->>S: 2 ADD 100
    S-->>C2: TOTAL 100.0
    C1->>S: 1 MULT 2
    S-->>C1: TOTAL 10.0
```

### Division by zero and square root of a negative number

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    C->>S: 0 JOIN
    S-->>C: UID 7
    C->>S: 7 ADD 17
    S-->>C: TOTAL 17.0
    C->>S: 7 DIV 0
    S-->>C: ERROR 1 17.0
    C->>S: 7 SUB 20
    S-->>C: TOTAL -3.0
    C->>S: 7 SRT
    S-->>C: ERROR 3 -3.0
```

### Empty memory slot

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    C->>S: 0 JOIN
    S-->>C: UID 7
    C->>S: 7 ADD 4
    S-->>C: TOTAL 4.0
    C->>S: 7 DIV REM 3
    S-->>C: ERROR 2 4.0
    C->>S: 7 MEM 3
    S-->>C: TOTAL 4.0
    C->>S: 7 DIV REM 3
    S-->>C: TOTAL 1.0
```

### Non functional example : Message before joining, unknown message and wrong UID

```mermaid
sequenceDiagram
    participant C as Client
    participant S as Server
    C->>S: 7 ADD 5
    S-->>C: ERROR -2 0.0
    C->>S: 0 JOIN
    S-->>C: UID 7
    C->>S: 7 HELLO
    S-->>C: ERROR -1 0.0
    C->>S: 7 ADD abc
    S-->>C: ERROR -1 0.0
    C->>S: 8 ADD 5
    S-->>C: ERROR -2 0.0
```
