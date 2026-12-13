
# Diagram klas - Gra w warcaby

```mermaid
classDiagram
    class Game {
        -Board board
        -PieceColor currentTurn
        -boolean gameOver
        -PieceColor winner
        +makeMove(String move) boolean
        +getBoard() Board
        +getCurrentTurn() PieceColor
        +isGameOver() boolean
        +getWinner() PieceColor
        +getBoardAsString() String
    }

    class Board {
        -Field[][] fields
        +getField(int row, int column) Field
        -createFields()
        -placePieces()
    }

    class Field {
        -Position position
        -boolean dark
        -Piece piece
        +getPosition() Position
        +isDark() boolean
        +getPiece() Piece
        +setPiece(Piece piece)
        +isEmpty() boolean
    }

    class Piece {
        -PieceColor color
        +getColor() PieceColor
    }

    class Position {
        -int row
        -int column
        +getRow() int
        +getColumn() int
    }

    class PieceColor {
        <<enumeration>>
        WHITE
        BLACK
    }

    class GameServer {
        -int port
        -List~ClientHandler~ clients
        -ServerSocket serverSocket
        -int boundPort
        +GameServer(int port)
        +start() throws IOException
        +broadcast(String message) void
        +getBoundPort() int
        +stop() void
        +main(String[] args) void
    }

    class ClientHandler {
        -Socket socket
        -PieceColor playerColor
        -Game game
        -GameServer server
        -PrintWriter out
        -BufferedReader in
        +ClientHandler(Socket socket, PieceColor playerColor, Game game, GameServer server)
        +sendMessage(String message) void
        +run() void
        -handleMove(String move) void
        +closeConnection() void
    }

    class GameClient {
        -ConsoleBoardRenderer renderer
        -String myColor
        +start(String host, int port) void
        -listenToServer(BufferedReader in) void
        +main(String[] args) void
    }

    class ConsoleBoardRenderer {
        +render(String boardData) void
    }

    class Runnable {
        <<interface>>
    }

    Game *-- Board
    Board *-- Field
    Field --> Position
    Field o-- Piece
    Piece --> PieceColor
    Game --> PieceColor

    GameServer o-- ClientHandler
    ClientHandler --> Game
    ClientHandler --> GameServer
    ClientHandler --> PieceColor
    ClientHandler ..|> Runnable

    GameClient --> ConsoleBoardRenderer
```
