package rushhour.persistence;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhour.model.Board;
import rushhour.model.Car;
import rushhour.model.GamePhase;
import rushhour.model.GameState;
import rushhour.model.Orientation;
import rushhour.model.PlayerType;
import rushhour.model.Position;
import rushhour.model.Truck;
import rushhour.model.Vehicle;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BoardPersistence {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardPersistence.class);
    private final XmlMapper xmlMapper = new XmlMapper();

    public void saveToTextFile(Board board, Path filePath) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(board.getRows() + " " + board.getCols());
        lines.add(board.getHumanExit().row() + " " + board.getHumanExit().col() + " "
                + board.getAiExit().row() + " " + board.getAiExit().col());

        for (Vehicle v : board.getVehicles()) {
            String type = (v instanceof Truck) ? "TRUCK" : "CAR";
            lines.add(String.format("%s %c %s %d %d %b",
                    type,
                    v.getId(),
                    v.getOrientation().name(),
                    v.getHeadPosition().row(),
                    v.getHeadPosition().col(),
                    v.isTarget()));
        }

        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }
        Files.write(filePath, lines);
        LOGGER.info("Pálya elmentve szövegfájlba: {}", filePath);
    }

    public Board loadFromTextFile(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(filePath).stream()
                .map(String::trim)
                .filter(line -> !line.isEmpty() && !line.startsWith("#"))
                .toList();

        if (lines.size() < 2) {
            throw new IOException("Érvénytelen pálya fájl: túl kevés sor.");
        }

        try {
            String[] dims = lines.get(0).split("\\s+");
            if (dims.length < 2) {
                throw new IOException("Érvénytelen méretsor a pályafájlban.");
            }
            int rows = Integer.parseInt(dims[0]);
            int cols = Integer.parseInt(dims[1]);

            String[] exits = lines.get(1).split("\\s+");
            if (exits.length < 4) {
                throw new IOException("Érvénytelen kijáratsor a pályafájlban.");
            }
            Position humanExit = new Position(Integer.parseInt(exits[0]), Integer.parseInt(exits[1]));
            Position aiExit = new Position(Integer.parseInt(exits[2]), Integer.parseInt(exits[3]));

            List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 2; i < lines.size(); i++) {
                String[] parts = lines.get(i).split("\\s+");
                if (parts.length < 5) {
                    throw new IOException("Érvénytelen járműsor (" + (i + 1) + ". sor): " + lines.get(i));
                }
                String type = parts[0].toUpperCase();
                if (parts[1].length() != 1) {
                    throw new IOException("Érvénytelen járműazonosító: " + parts[1]);
                }
                char id = parts[1].charAt(0);
                Orientation orientation = Orientation.valueOf(parts[2].toUpperCase());
                Position pos = new Position(Integer.parseInt(parts[3]), Integer.parseInt(parts[4]));
                boolean target = parts.length > 5 && Boolean.parseBoolean(parts[5]);

                if ("TRUCK".equals(type)) {
                    vehicles.add(new Truck(id, orientation, pos));
                } else if ("CAR".equals(type)) {
                    vehicles.add(new Car(id, orientation, pos, target));
                } else {
                    throw new IOException("Ismeretlen járműtípus: " + type);
                }
            }

            Board board = new Board(rows, cols, vehicles, humanExit, aiExit);
            LOGGER.info("Pálya betöltve szövegfájlból: {}", filePath);
            return board;
        } catch (IllegalArgumentException e) {
            throw new IOException("Érvénytelen tartalom a pályafájlban: " + e.getMessage(), e);
        }
    }

    public void saveGameStateToXml(GameState state, Path filePath) throws IOException {
        GameStateXmlDto dto = GameStateXmlDto.fromGameState(state);
        if (filePath.getParent() != null) {
            Files.createDirectories(filePath.getParent());
        }
        xmlMapper.writerWithDefaultPrettyPrinter().writeValue(filePath.toFile(), dto);
        LOGGER.info("Teljes játékállás elmentve XML-be: {}", filePath);
    }

    public void loadGameStateFromXml(GameState targetState, Path filePath) throws IOException {
        GameStateXmlDto dto = xmlMapper.readValue(filePath.toFile(), GameStateXmlDto.class);
        try {
            dto.applyTo(targetState);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IOException("Érvénytelen játékállás az XML fájlban: " + e.getMessage(), e);
        }
        LOGGER.info("Teljes játékállás betöltve XML-ből: {}", filePath);
    }

    public static class GameStateXmlDto {
        public String humanPlayerName;
        public String phase;
        public String currentPlayer;
        public int rows;
        public int cols;
        public int humanExitRow;
        public int humanExitCol;
        public int aiExitRow;
        public int aiExitCol;
        public List<VehicleXmlDto> vehicles = new ArrayList<>();

        public static GameStateXmlDto fromGameState(GameState state) {
            Board board = state.getBoard();
            GameStateXmlDto dto = new GameStateXmlDto();
            dto.humanPlayerName = state.getHumanPlayerName();
            dto.phase = state.getPhase().name();
            dto.currentPlayer = state.getCurrentPlayer().name();
            dto.rows = board.getRows();
            dto.cols = board.getCols();
            dto.humanExitRow = board.getHumanExit().row();
            dto.humanExitCol = board.getHumanExit().col();
            dto.aiExitRow = board.getAiExit().row();
            dto.aiExitCol = board.getAiExit().col();
            for (Vehicle v : board.getVehicles()) {
                VehicleXmlDto vDto = new VehicleXmlDto();
                vDto.type = (v instanceof Truck) ? "TRUCK" : "CAR";
                vDto.id = String.valueOf(v.getId());
                vDto.orientation = v.getOrientation().name();
                vDto.row = v.getHeadPosition().row();
                vDto.col = v.getHeadPosition().col();
                vDto.target = v.isTarget();
                dto.vehicles.add(vDto);
            }
            return dto;
        }

        public void applyTo(GameState state) {
            if (vehicles == null) {
                throw new IllegalArgumentException("Hiányzó járműlista az XML-ben.");
            }
            List<Vehicle> list = new ArrayList<>();
            for (VehicleXmlDto vDto : vehicles) {
                if (vDto == null || vDto.id == null || vDto.id.length() != 1 || vDto.orientation == null) {
                    throw new IllegalArgumentException("Hiányos vagy érvénytelen járműadat az XML-ben.");
                }
                Orientation ori = Orientation.valueOf(vDto.orientation.toUpperCase());
                Position pos = new Position(vDto.row, vDto.col);
                char id = vDto.id.charAt(0);
                if ("TRUCK".equalsIgnoreCase(vDto.type)) {
                    list.add(new Truck(id, ori, pos));
                } else if ("CAR".equalsIgnoreCase(vDto.type)) {
                    list.add(new Car(id, ori, pos, vDto.target));
                } else {
                    throw new IllegalArgumentException("Ismeretlen járműtípus az XML-ben: " + vDto.type);
                }
            }
            Board restoredBoard = new Board(rows, cols, list,
                    new Position(humanExitRow, humanExitCol),
                    new Position(aiExitRow, aiExitCol));
            PlayerType restoredPlayer = PlayerType.valueOf(currentPlayer.toUpperCase());
            GamePhase restoredPhase = GamePhase.valueOf(phase.toUpperCase());

            state.setBoard(restoredBoard);
            state.setHumanPlayerName(humanPlayerName);
            state.setCurrentPlayer(restoredPlayer);
            state.setPhase(restoredPhase);
            state.setWinner(null);
        }
    }

    public static class VehicleXmlDto {
        public String type;
        public String id;
        public String orientation;
        public int row;
        public int col;
        public boolean target;
    }
}