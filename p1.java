import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Scanner;

import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;



class ChessPlayer {
    String name;
    int rating;

    public ChessPlayer(String name, int rating) {
        this.name = name;
        this.rating = rating;
    }

    public int getRating() {
        return rating;
    }
    public String getName() {
        return name;
    }


    public String toString() {
        return name;
    }
}

class ChessTournament {
    public static ChessPlayer player2;
    public static ChessPlayer player1;
    static PriorityQueue<ChessPlayer> playersQueue = new PriorityQueue<>(Comparator.comparing(ChessPlayer::getRating));
    static JFrame window;
   
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        ChessTournament.t = new Chess();
        String driverName = "com.mysql.cj.jdbc.Driver";
        Class.forName(driverName);
        System.out.println("Driver loaded successfully...");
        String dbUrl = "jdbc:mysql://localhost:3306/chess";
        String dbUser = "root";
        String dbPass = "";
        Connection con = DriverManager.getConnection(dbUrl, dbUser, dbPass);
        if (con != null) {
            System.out.println("Connection successfully...");
        } else {
            System.out.println("Connection unsuccessful...");
          
        }
        System.out.println("1. Sign in");
        System.out.println("2. Log in");
        System.out.println("3. to view the players move");
        System.out.println("4. exit");
        int choice = scanner.nextInt();
        scanner.nextLine();
        switch (choice) {
            case 1:
                signIn(scanner, con);
                break;
            case 2:
                login(scanner, con);
                break;
            case 3:
             Chess.playermove();
                break;
                case 4:
                System.out.println("thank you...");
                break;
        }
    }

    static void signIn(Scanner scanner, Connection conn) throws SQLException {
        System.out.println("Enter username: ");
        String username = scanner.nextLine();
        System.out.println("Enter password: ");
        String password = scanner.nextLine();
        PreparedStatement stmt = conn.prepareStatement("INSERT INTO admin (username, password) VALUES (?, ?)");
        stmt.setString(1, username);
        stmt.setString(2, password);
        stmt.executeUpdate();
        System.out.println("Sign in in successfully!");
        return;
    }

    static void login(Scanner scanner, Connection conn) throws SQLException {
        boolean loggedIn = false;
        do {
            System.out.println("Enter username: ");
            String username = scanner.nextLine();
            System.out.println("Enter password: ");
            String password = scanner.nextLine();
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM admin WHERE username = ? AND password = ?");
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet result = stmt.executeQuery();
            if (result.next()) {
                System.out.println("Login in successfully!");
                startTournament(scanner, conn);
                loggedIn = true;
            } else {
                System.out.println("Invalid username or password! Please try again.");
                return;
            }
        } while (!loggedIn);
    }

    static Chess t;  

    static void startTournament(Scanner scanner, Connection conn) throws SQLException {
        System.out.println("Enter the number of players: ");
        int numPlayers = scanner.nextInt();
        scanner.nextLine();
        
        PriorityQueue<ChessPlayer> playersQueue = new PriorityQueue<>( Comparator.comparingInt(ChessPlayer::getRating));
            
        for (int i = 0; i < numPlayers; i++) {
            System.out.println("Enter player name: ");
            String name = scanner.nextLine();
            System.out.println("Enter player rating: ");
            int rating = scanner.nextInt();
            scanner.nextLine();
            PreparedStatement stmt = conn.prepareStatement("INSERT INTO player (name, rating) VALUES (?, ?)");
            stmt.setString(1, name);
            stmt.setInt(2, rating);
            stmt.executeUpdate();
            ChessPlayer player = new ChessPlayer(name, rating);
            playersQueue.add(player);
        }
    
        while (playersQueue.size() > 1) {
            ChessPlayer player1 = playersQueue.poll();
            ChessPlayer player2 = playersQueue.poll();
    
            if (player1 != null && player2 != null) {
                System.out.println("Match: " +player2.getName() + " vs. " + player1.getName() );
    
                t.startNewGame(player1, player2);
    
                synchronized (t) {
                    try {
                        t.wait();  
                    } catch (Exception e) {
                    }
                }
    
                ChessPlayer winner = t.getWinner();
                System.out.println("Winner: " + winner.getName());
                playersQueue.add(winner);  
            }
        }
    
        ChessPlayer tournamentWinner = playersQueue.poll();
        System.out.println("Tournament winner: " + (tournamentWinner != null ? tournamentWinner.getName() : "No winner"));

        System.exit(0);
    }
    
}
class Chess extends JPanel implements Runnable {
    static final int WIDTH = 800;
    static final int HEIGHT = 800;
    final int fps = 60;
    Thread gameThread;
    // Pieces
    ArrayList<piece> p = new ArrayList<>();
    static ArrayList<piece> sp = new ArrayList<>();

    piece activep,castling;
    // Color
    static final int white = 0;
    static final int black = 1;
    int currentcolor = white;

    board b = new board();
    mouse m = new mouse();
    
    
    public Chess() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);

        addMouseMotionListener(m);
        addMouseListener(m);

        setpieces();
        copypieces(p, sp);
    }
  public ChessPlayer getWinner() {
    if (isCheck()) {
        return currentcolor == Chess.white ? ChessTournament.player2 : ChessTournament.player1;
    } else {
        return ChessTournament.player2;  
    }
}

    public void run() {
        double drawInterval = 1000000 / fps;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
           lastTime = currentTime;
            if (delta >= 1) {
                try {
                    update();
                } catch (ClassNotFoundException | SQLException e) {
                    e.printStackTrace();
                }
                repaint();
                delta--;
            }
        }
    }

    private int moveNumber = 1;
    static int n;
    static int f;
    void update() throws ClassNotFoundException, SQLException {
        if (m.press) {
            if (activep == null) {
                for (piece p : sp) {
                    if (p.color == currentcolor && p.c == m.x / board.SQUARE && p.r == m.y / board.SQUARE) {
                        activep = p;
                    }
                }
            } else {
                simulate();
            }
        } else {
            if (activep != null) {
                int targetCol = m.x / board.SQUARE;
                int targetRow = m.y / board.SQUARE;
                
                if (activep instanceof king && Math.abs(targetCol - activep.c) == 2 && targetRow == activep.r) {
                    ((king) activep).castle(targetCol > activep.c ? 7 : 0);
                    activep.c = targetCol;
                    activep.r = targetRow;
                    activep.updatePosition();
                    
                    processMove(activep.c, activep.r, targetCol, targetRow);
                    moveNumber++;
                    
                    currentcolor = (currentcolor == white) ? black : white;
                } else if (activep.canmove(targetCol, targetRow) && canMoveWithoutCaptureOwnPiece(activep, targetCol, targetRow)) {
                    capturePiece(targetCol, targetRow);
                    activep.c = targetCol;
                    activep.r = targetRow;
                    activep.updatePosition();
                    
                    processMove(activep.c, activep.r, targetCol, targetRow);
                    moveNumber++;  
    
                    currentcolor = (currentcolor == white) ? black : white;
                } else {
                    activep.resetPosition();
                }
                activep = null;
            }
        }
    }
    
    public void startNewGame(ChessPlayer player1, ChessPlayer player2) {
        ChessTournament.player1 = player1;
        ChessTournament.player2 = player2;
    
        JFrame frame = new JFrame("Chess Game: " + player1 + " vs " + player2);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 800);
    
        ChessTournament.t = new Chess();  
        frame.add(ChessTournament.t);
    
        frame.pack();
        frame.setVisible(true);
    
        ChessTournament.t.launchgame();  
    }
    
    
    static void playermove() throws ClassNotFoundException, SQLException{
        String drivername="com.mysql.cj.jdbc.Driver";
        Class.forName(drivername);
        String dburl="jdbc:mysql://localhost:/chess";
        String dbuser="root";
        String dbpass="";
        Connection con=DriverManager.getConnection(dburl,dbuser,dbpass);
        String sql="select * from move";
        PreparedStatement pst = con.prepareStatement(sql);

        ResultSet rs = pst.executeQuery();
        int no=1;
        System.out.println(
					"*****************************************************************************");
			System.out
					.println("move_number     piece_type       color             to_col             to_row ");
			System.out.println(
					"*****************************************************************************");
        while(rs.next()){
            if(rs.getInt(1)==1){
            System.out.println(" match  "+no++);
            System.out.println();
            System.out.println(rs.getInt(1)+"              "+rs.getString(4)+"               "+rs.getString(5)+"                 "+rs.getInt(2)+"                 "+rs.getInt(3));}
            else{
                System.out.println(rs.getInt(1)+"              "+rs.getString(4)+"               "+rs.getString(5)+"                 "+rs.getInt(2)+"                 "+rs.getInt(3));}

            
        }
       

    }

boolean processMove(int fromCol, int fromRow, int toCol, int toRow) throws SQLException, ClassNotFoundException {
    String drivername="com.mysql.cj.jdbc.Driver";
    Class.forName(drivername);
    String dburl="jdbc:mysql://localhost:/chess";
    String dbuser="root";
    String dbpass="";
    Connection con=DriverManager.getConnection(dburl,dbuser,dbpass);
   

    try  {
        String sql = "INSERT INTO move (move_number, to_col, to_row, piece_type, color) VALUES ( ?, ?, ?, ?,?)";
        PreparedStatement pst = con.prepareStatement(sql);

        pst.setInt(1, moveNumber);  
        pst.setInt(2, toCol);
        pst.setInt(3, toRow);
        pst.setString(4, activep.getClass().getSimpleName());  
        pst.setString(5, (activep.color == Chess.white) ? "White" : "Black");

        pst.executeUpdate();
    } catch (SQLException e) {
        e.printStackTrace();
    }

    if (isCheck()) {
        ChessPlayer winner;
        if (currentcolor == Chess.white) {
            winner = ChessTournament.player1;
        } else {
            winner = ChessTournament.player2;
        }

        JOptionPane.showMessageDialog(null, "Checkmate! " + winner + " wins.");

        ChessTournament.playersQueue.add(winner);

        synchronized (this) {
            this.notify(); 
        }
    }
    return false;
}
          boolean launchgame() {
              gameThread = new Thread(this);
              gameThread.start();
              if(currentcolor==Chess.white)
                  return true;
                 else{
                  return false;
                 }  
         }
    void simulate() {
        if (activep != null) {
            activep.x = m.x - board.SQUARE / 2;
            activep.y = m.y - board.SQUARE / 2;
        }
    }
    void setpieces() {
        // White pieces
        p.add(new pawn(white, 0, 6));
        p.add(new pawn(white, 1, 6));
        p.add(new pawn(white, 2, 6));
        p.add(new pawn(white, 3, 6));
        p.add(new pawn(white, 4, 6));
        p.add(new pawn(white, 5, 6));
        p.add(new pawn(white, 6, 6));
        p.add(new pawn(white, 7, 6));
        p.add(new rook(white, 0, 7));
        p.add(new rook(white, 7, 7));
        p.add(new knight(white, 1, 7));
        p.add(new knight(white, 6, 7));
        p.add(new bishop(white, 2, 7));
        p.add(new bishop(white, 5, 7));
        p.add(new queen(white, 3, 7));
        p.add(new king(white, 4, 7));

        // Black pieces
        p.add(new pawn(black, 0, 1));
        p.add(new pawn(black, 1, 1));
        p.add(new pawn(black, 2, 1));
        p.add(new pawn(black, 3, 1));
        p.add(new pawn(black, 4, 1));
        p.add(new pawn(black, 5, 1));
        p.add(new pawn(black, 6, 1));
        p.add(new pawn(black, 7, 1));
        p.add(new rook(black, 0, 0));
        p.add(new rook(black, 7, 0));
        p.add(new knight(black, 1, 0));
        p.add(new knight(black, 6, 0));
        p.add(new bishop(black, 2, 0));
        p.add(new bishop(black, 5, 0));
        p.add(new queen(black, 3, 0));
        p.add(new king(black, 4, 0));
    }

    void copypieces(ArrayList<piece> s, ArrayList<piece> t) {
        t.clear();
        for (int i = 0; i < s.size(); i++) {
            t.add(s.get(i));
        }
    }

    
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        // Board
        board.draw(g2);
    
        ArrayList<piece> piecesToDraw = new ArrayList<>(sp);
    
        // Pieces
        for (piece p : piecesToDraw) {
            p.draw(g2);
        }
    }
    
    

    boolean canMoveWithoutCaptureOwnPiece(piece activep, int targetcol, int targetrow) {
        for (piece p : sp) {
            if (p.c == targetcol && p.r == targetrow && p.color == activep.color) {
                return false;
            }
        }
        return true;
    }

    void capturePiece(int targetcol, int targetrow) {
        for (int i = 0; i < sp.size(); i++) {
            piece p = sp.get(i);
            if (p.c == targetcol && p.r == targetrow && p.color != activep.color) {
                sp.remove(i);
                break;
            }
        }
    }
    
    boolean isCheck() {
        king currentKing = null;
        for (piece p : sp) {
            if (p instanceof king && p.color == currentcolor) {
                currentKing = (king) p;
                break;
            }
        }
        if (currentKing == null) return false;  
        for (piece p : sp) {
            if (p.color != currentcolor && p.canmove(currentKing.c, currentKing.r)) {
                return true;
            }
        }
        return false;
    }
    
    
}
class board {
    final static int COL = 8;
    final static int ROW = 8;
    final static int SQUARE = 100;

    static void draw(Graphics2D g2) {
        int c = 0;
        for (int i = 0; i < ROW; i++) {
            for (int j = 0; j < COL; j++) {
                if (c == 0) {
                    g2.setColor(new Color(240, 217, 181));
                    c = 1;
                } else {
                    g2.setColor(new Color(181, 136, 99));
                    c = 0;
                }
                g2.fillRect(j * SQUARE, i * SQUARE, SQUARE, SQUARE);
            }
            if (c == 0) {
                c = 1;
            } else {
                c = 0;
            }
        }
    }
}

class piece {
    BufferedImage image;
    int x, y;
    int c, r, prec, prer;
    int color;

    static int co;
    static int ro;
    piece(int color, int col, int row) {
        this.color = color;
        this.r = row;
        this.c = col;
        x = getx(col);
        y = gety(row);
        prec = col;
        prer = row;
    }

    
    BufferedImage getImage(String imagepath) {
        BufferedImage image = null;
        try {
            image = ImageIO.read(getClass().getResourceAsStream(imagepath + ".png"));
        }catch (Exception e) {
            }
        return image;
    }

    int getx(int col) {
        return col * board.SQUARE;
    }

    int gety(int row) {
        return row * board.SQUARE;
    }

    int getcol(int x) {
        return (x + board.SQUARE / 2) / board.SQUARE;
    }

    int getrow(int x) {
        return (y + board.SQUARE / 2) / board.SQUARE;
    }

    void draw(Graphics2D g2) {
        g2.drawImage(image, x, y, board.SQUARE, board.SQUARE, null);
    }

    void updatePosition() {
        x = getx(c);
        y = gety(r);
        prec = c;
        prer = r;
    }

    void resetPosition() {
        c = prec;
        r = prer;
        x = getx(c);
        y = gety(r);
    }

    boolean canmove(int targetcol, int targetrow) {
        return false;
    }

    boolean inboard(int targetcol, int targetrow) {
        if (targetcol >= 0 && targetcol <= 7 && targetrow >= 0 && targetrow <= 7) return true;
        return false;
    }
}

class pawn extends piece {
    pawn(int color, int col, int row) {
        super(color, col, row);
        if (color == Chess.white) {
            image = getImage("/chess/pieces/WPawn");
        } else {
            image = getImage("/chess/pieces/BPawn");
        }
    }

    boolean canmove(int targetcol, int targetrow) {
        if (!inboard(targetcol, targetrow)) return false;

        int dir;
        if (color == Chess.white) {
            dir = -1;
        } else {
            dir = 1;
        }
        int startRow;
        if (color == Chess.white) {
            startRow = 6;
        } else {
            startRow = 1;
        }
        
    
        // Move one step forward
        if (targetcol == c && targetrow == r + dir && !isPieceAt(targetcol, targetrow)) {
            return true;
        }
        // Initial double step
        if (targetcol == c && r == startRow && targetrow == r + 2 * dir && !isPieceAt(targetcol, targetrow) && !isPieceAt(targetcol, r + dir)) {
            return true;
        }
        // Capture move
        if (Math.abs(targetcol - c) == 1 && targetrow == r + dir && isOpponentPieceAt(targetcol, targetrow)) {
            return true;
        }

        return false;
    }

    static boolean isPathClear(piece p, int targetCol, int targetRow) {
        int currentCol = p.c;
        int currentRow = p.r;

        if (currentCol == targetCol) { // Vertical movement
            int step;
            if ((targetRow - currentRow) > 0) {
                step = 1;
            } else {
                step = -1;
            }
            
            for (int row = currentRow + step; row != targetRow; row += step) {
                if (isPieceAt(currentCol, row)) return false;
            }
        } else if (currentRow == targetRow) { // Horizontal movement
            int step;
            if ((targetCol - currentCol) > 0) {
                step = 1;
            } else {
                step = -1;
            }
            
            for (int col = currentCol + step; col != targetCol; col += step) {
                if (isPieceAt(col, currentRow)) return false;
            }
        } else { // Diagonal movement
            int stepCol, stepRow;

            if ((targetCol - currentCol) > 0) {
                stepCol = 1;
            } else {
                stepCol = -1;
            }
            
            if ((targetRow - currentRow) > 0) {
                stepRow = 1;
            } else {
                stepRow = -1;
            }
            
            int col = currentCol + stepCol;
            int row = currentRow + stepRow;
            while (col != targetCol && row != targetRow) {
                if (isPieceAt(col, row)) return false;
                col += stepCol;
                row += stepRow;
            }
        }
        return true;
    }
    static boolean isPieceAt(int col, int row) {
        for (piece p : Chess.sp) {
            if (p.c == col && p.r == row) {
                return true;
            }
        }
        return false;
    }
    boolean isOpponentPieceAt(int col, int row) {
        for (piece p : Chess.sp) {
            if (p.c == col && p.r == row && p.color != this.color) {
                return true;
            }
        }
        return false;
    }
}

class rook extends piece {
    rook(int color, int col, int row) {
        super(color, col, row);
        if (color == Chess.white) {
            image = getImage("/chess/pieces/WRook");
        } else {
            image = getImage("/chess/pieces/BRook");
        }
    }
    boolean canmove(int targetcol, int targetrow) {
        if (!inboard(targetcol, targetrow)) return false;
        if ((targetcol == c || targetrow == r) && pawn.isPathClear(this, targetcol, targetrow)) return true; 
        return false;
    }
}

class knight extends piece {
    knight(int color, int col, int row) {
        super(color, col, row);
        if (color == Chess.white) {
            image = getImage("/chess/pieces/WKnight");
        } else {
            image = getImage("/chess/pieces/BKnight");
        }
    }
    boolean canmove(int targetcol, int targetrow) {
        if (!inboard(targetcol, targetrow)) return false;
        int colDiff = Math.abs(targetcol - c);
        int rowDiff = Math.abs(targetrow - r);
        if ((colDiff == 2 && rowDiff == 1) || (colDiff == 1 && rowDiff == 2)) return true; // L shape move
        return false;
    }
}

class bishop extends piece {
    bishop(int color, int col, int row) {
        super(color, col, row);
        if (color == Chess.white) {
            image = getImage("/chess/pieces/WBishop");
        } else {
            image = getImage("/chess/pieces/BBishop");
        }
    }
    boolean canmove(int targetcol, int targetrow) {
        if (!inboard(targetcol, targetrow)) return false;
        int colDiff = Math.abs(targetcol - c);
        int rowDiff = Math.abs(targetrow - r);
        if (colDiff == rowDiff && pawn.isPathClear(this, targetcol, targetrow)) return true; // diagonal move
        return false;
    }
}

class queen extends piece {
    queen(int color, int col, int row) {
        super(color, col, row);
        if (color == Chess.white) {
            image = getImage("/chess/pieces/WQueen");
        } else {
            image = getImage("/chess/pieces/BQueen");
        }
    }
    boolean canmove(int targetcol, int targetrow) {
        if (!inboard(targetcol, targetrow)) return false;
        int colDiff = Math.abs(targetcol - c);
        int rowDiff = Math.abs(targetrow - r);
        if ((colDiff == rowDiff || targetcol == c || targetrow == r) && pawn.isPathClear(this, targetcol, targetrow)) return true; // diagonal, horizontal, or vertical move
        return false;
    }
}
class king extends piece {
    king(int color, int col, int row) {
        super(color, col, row);
        if (color == Chess.white) {
            image = getImage("/chess/pieces/WKing");
        } else {
            image = getImage("/chess/pieces/BKing");
        }
    }
    boolean canmove(int targetcol, int targetrow) {
        if (!inboard(targetcol, targetrow)) return false;
        int colDiff = Math.abs(targetcol - c);
        int rowDiff = Math.abs(targetrow - r);
        if (colDiff <= 1 && rowDiff <= 1) return true;
     
        return false;
    }
    boolean canCastle(int rookCol) {
        if (this.prec != 4 || this.prer != this.r || rookCol == 4) return false;
         int direction;
           if (rookCol > this.c) {
              direction = 1;
             } else {
                 direction = -1;
             }  
        for (int col = this.c + direction; col != rookCol; col += direction) {
            if (pawn.isPieceAt(col, this.r)) return false;
        }
        
        return true;
    }
    boolean castle(int rookCol) {
        if (canCastle(rookCol)) {
            int direction;
            if (rookCol > this.c) {
                direction = 1;
            } else {
                direction = -1;
            }
                this.c += 2 * direction;
            updatePosition();
            for (piece p : Chess.sp) {
                if (p instanceof rook && p.c == rookCol && p.r == this.r) {
                    p.c = this.c - direction;
                    p.updatePosition();
                    break;
                }
            }
        }
        return true;
    } 
}
class mouse extends MouseAdapter {
    static int x;
    static int y;
    boolean press;

    public void mousePressed(MouseEvent e) {
        press = true;
        x = e.getX();
        y = e.getY();
    }

    public void mouseReleased(MouseEvent e) {
        press = false;
    }

    public void mouseDragged(MouseEvent e) {
        x = e.getX();
        y = e.getY();
    }

    public void mouseMoved(MouseEvent e) {
        x = e.getX();
        y = e.getY();
    }

}