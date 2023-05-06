package de.lmu.sep.sephphh.shared.map.wrapper;

import com.squareup.moshi.JsonAdapter;
import com.squareup.moshi.Moshi;
import de.lmu.sep.sephphh.shared.Orientation;
import de.lmu.sep.sephphh.shared.map.FieldType;

import java.io.IOException;
import java.util.List;

public class Field {
    public FieldType type;
    public String isOnBoard;
    public Integer speed;
    public List<Orientation> orientations;
    public List<Integer> registers;
    public Integer count;

    /**
     * For creating a JSON for each possible tile. When a value is not used, it is set to null and automatically not added to the JSON.
     * @param type The type of the field. See {@link FieldType}
     * @param isOnBoard Name of the board this tile is on
     * @param speed For ConveyorBelts. Green = 1, Blue = 2
     * @param orientations List of Directions, used for various tiles
     * @param registers List of registers where the Tile is activated. Exclusively for PushPanels.
     * @param count Used for various tiles
     * @author Mario Sögtrop
     */
    public Field(FieldType type, String isOnBoard, Integer speed, List<Orientation> orientations, List<Integer> registers, Integer count) {
        this.type = type;
        this.isOnBoard = isOnBoard;
        this.speed = speed;
        this.orientations = orientations;
        this.registers = registers;
        this.count = count;
    }



    public static JsonAdapter<Field> createJsonAdapterInstance() {
        Moshi moshi = new Moshi.Builder().build();
        return moshi.adapter(Field.class);
    }

    public static Field unwrapFromJson(String jsonString) throws IOException {
        JsonAdapter<Field> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.fromJson(jsonString);
    }

    public String wrapInJson() {
        JsonAdapter<Field> jsonAdapter = createJsonAdapterInstance();
        return jsonAdapter.toJson(this);
    }

    public String getIsOnBoard() {
        return isOnBoard;
    }

    public int getSpeed() {
        return speed;
    }

    public List<Orientation> getOrientations() {
        return orientations;
    }

    public FieldType getType() {
        return type;
    }

    public List<Integer> getRegisters() {
        return registers;
    }

    public int getCount() {
        return count;
    }

    public void setOrientations(List<Orientation> orientations) {
        this.orientations = orientations;
    }
}