
# Diagram klas - Gra w warcaby

```mermaid
classDiagram
     class Game {
        -Board board
        -PieceColor currentTurn
        -boolean gameOver
        -PieceColor winner
        -boolean draw
        -int kingMovesCounter
        -Map~String, Integer~ positionsCounter
        +Game()
        +Game(Board board, PieceColor currentTurn)
        +makeMove(String moveText) boolean
        +getLegalMoves() List~Move~
        +resign(PieceColor color) void
        +getBoard() Board
        +getCurrentTurn() PieceColor
        +isGameOver() boolean
        +getWinner() PieceColor
        +isDraw() boolean
        +getBoardAsString() String
        -findCaptures(...) void
        -addSimpleMoves(...) void
        -executeMove(Move move) void
    }

    class Move {
        -List~Position~ path
        -List~Position~ captured
        +getPath() List~Position~
        +getCaptured() List~Position~
        +getStart() Position
        +getEnd() Position
        +isCapture() boolean
        +toString() String
    }

    class Board {
        -Field[][] fields
        +Board()
        +Board(boolean empty)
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
        -boolean king
        +getColor() PieceColor
        +isKing() boolean
        +promote() void
    }

    class Position {
        -int row
        -int column
        +getRow() int
        +getColumn() int
        +equals(Object other) boolean
        +hashCode() int
        +toString() String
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
    Game ..> Move
    Move --> Position

    GameServer o-- ClientHandler
    ClientHandler --> Game
    ClientHandler --> GameServer
    ClientHandler --> PieceColor
    ClientHandler ..|> Runnable

    GameClient --> ConsoleBoardRenderer
```
