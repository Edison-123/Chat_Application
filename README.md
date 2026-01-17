JAVA SOCKET CHAT APPLICATION
============================

PROJECT OVERVIEW
----------------
This project is a multi-client real-time chat application developed using Java.
It uses Java Sockets for network communication, JavaFX for the client-side user
interface, and MySQL for persistent storage of users and messages.

The application follows a client–server architecture where multiple clients
connect to a central server and exchange messages in real time. The system
supports public chat, private messaging, and group chat, all backed by a
database.

--------------------------------------------------------------------------

FEATURES
--------
1. Public chat (broadcast to all connected users)
2. Private messaging between specific users
3. Group chat functionality
4. JavaFX-based desktop client UI
5. Message type selection via UI (Public / Private / Group)
6. Multi-threaded server (one thread per client)
7. MySQL database integration using JDBC
8. Persistent storage of users and messages

--------------------------------------------------------------------------

TECHNOLOGIES USED
-----------------
- Java
- Java Sockets
- Java Multithreading
- JavaFX
- MySQL
- JDBC (MySQL Connector/J)
- Git & GitHub

--------------------------------------------------------------------------

PROJECT STRUCTURE
-----------------
src/
 ├── ChatServer.java
 ├── ClientHandler.java
 ├── ChatClientFX.java
 ├── DBUtil.java
 └── TestDB.java (used only for testing DB connection)

lib/
 └── mysql-connector-j-x.x.x.jar

README.txt
.gitignore

--------------------------------------------------------------------------

ARCHITECTURE OVERVIEW
--------------------

SERVER SIDE
-----------
1. ChatServer.java
   - Starts a server socket on a fixed port.
   - Listens for incoming client connections.
   - Creates a new ClientHandler thread for each client.
   - Maintains active clients and chat groups.

2. ClientHandler.java
   - Runs as a separate thread per client.
   - Receives messages from the client.
   - Identifies message type (public, private, group).
   - Routes messages to appropriate recipients.
   - Stores users and messages in the MySQL database.

The server is fully multi-threaded, allowing multiple users to chat
simultaneously without blocking.

--------------------------------------------------------------------------

CLIENT SIDE (JavaFX UI)
----------------------

1. Username Prompt
   - When the client starts, a dialog box appears asking the user to enter
     a username.
   - This username uniquely identifies the client on the server and is used
     for messaging and database storage.

2. Main Chat Window
   The main UI consists of the following components:

   a. Chat Display Area
      - Implemented using a read-only TextArea.
      - Displays system messages, join notifications, and chat messages.

   b. Message Type Selector
      - A ComboBox with three options:
        - Public
        - Private
        - Group
      - Determines how the message will be sent and processed by the server.

   c. Target Field (Username / Group)
      - A TextField next to the message type selector.
      - Disabled when "Public" is selected.
      - Enabled when:
        - "Private" is selected → expects a username
        - "Group" is selected → expects a group name

   d. Message Input Field
      - Used to type the actual message content.

   e. Send Button
      - Sends the message to the server.
      - Message can also be sent by pressing Enter.

--------------------------------------------------------------------------

MESSAGE SENDING LOGIC (UI TO SERVER)
------------------------------------

Based on the selected message type, the client formats messages internally
before sending them to the server.

Public Message:
  - UI Mode: Public
  - Target Field: Disabled
  - Sent Format:
    Hello everyone

Private Message:
  - UI Mode: Private
  - Target Field: Username
  - Sent Format:
    @username Hello

Group Message:
  - UI Mode: Group
  - Target Field: Group name
  - Sent Format:
    #groupName Hello group

The server uses these prefixes to identify and route messages correctly.

--------------------------------------------------------------------------

GROUP FUNCTIONALITY
-------------------
- Users must join a group before sending group messages.
- Group joining is done using the command:
  /join groupName
- Once joined, users can send group messages using the Group mode in the UI.
- Group messages are delivered only to members of that group and are stored
  in the database.

--------------------------------------------------------------------------

DATABASE INTEGRATION
--------------------
The application uses a MySQL database named `chat_app`.

Tables used:

1. users
   - Stores usernames when clients connect.

2. messages
   - Stores all messages with:
     sender
     receiver (ALL / username / group name)
     type (PUBLIC / PRIVATE / GROUP)
     content
     timestamp

3. chat_groups
   - Stores chat group information.

4. group_members
   - Stores user-to-group relationships.

DBUtil.java centralizes all database connection logic using JDBC.

--------------------------------------------------------------------------

APPLICATION FLOW
----------------
1. Start MySQL server.
2. Start ChatServer.
3. Start ChatClientFX.
4. User enters username.
5. Server registers the user and stores it in the database.
6. User selects message type (Public / Private / Group).
7. User enters message (and target if required).
8. Server routes and stores the message.
9. All connected clients receive messages in real time.

--------------------------------------------------------------------------

HOW TO RUN THE PROJECT
---------------------
Prerequisites:
- Java JDK (17 or higher recommended)
- MySQL Server
- MySQL Connector/J JDBC driver

Steps:
1. Start MySQL Server.
2. Create database:
   CREATE DATABASE chat_app;
3. Create required tables.
4. Add MySQL Connector/J JAR to the project.
5. Update database credentials in DBUtil.java.
6. Run ChatServer.java.
7. Run ChatClientFX.java.
8. Open multiple clients to test chat functionality.

--------------------------------------------------------------------------

LEARNING OUTCOMES
-----------------
- Understanding client–server architecture
- Practical socket programming in Java
- Multi-threading with Java threads
- Database connectivity using JDBC
- JavaFX UI development
- Designing a simple message protocol
- Persisting real-time data using MySQL

--------------------------------------------------------------------------

FUTURE IMPROVEMENTS
-------------------
- User authentication with passwords
- Loading chat history on login
- Online/offline user status
- UI enhancements
- Improved error handling
- REST-based backend migration

--------------------------------------------------------------------------

AUTHOR
------
Your Name
Java Backend Developer / SDE Intern Aspirant
