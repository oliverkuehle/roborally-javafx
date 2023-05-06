package de.lmu.sep.sephphh.shared;

import static java.lang.Math.abs;

/**
 * class for coordinates
 *
 * @author Tobias
 */
public class Coordinates {
    private int yAxis;
    private int xAxis;

    public Coordinates(int xAxis, int yAxis) {
        this.yAxis = yAxis;
        this.xAxis = xAxis;
    }

    /**
     * Returns distance from target position
     */
    public int getDistance(Coordinates target){
        int xDistance = abs(this.getXAxis() - target.getXAxis());
        int yDistance = abs(this.getYAxis() - target.getYAxis());
        return xDistance + yDistance;
    }

    /**
     * Moves the Coordinates one step into the given Direction
     */
    public void setNext(Orientation orientation){
        switch (orientation){
            case top -> yAxis--;
            case right -> xAxis++;
            case bottom -> yAxis++;
            case left -> xAxis--;
        }
    }

    /**
     * @return the Coordinates one step into the given Direction
     */
    public Coordinates getNext(Orientation orientation){
        switch (orientation){
            case top -> {
                return new Coordinates(xAxis, yAxis - 1);
            }
            case right -> {
                return new Coordinates(xAxis + 1, yAxis);
            }
            case bottom -> {
                return new Coordinates(xAxis, yAxis + 1);
            }
            case left -> {
                return new Coordinates(xAxis - 1, yAxis);
            }
        }
        return null;
    }

    public int getYAxis() {
        return yAxis;
    }

    public int getXAxis() {
        return xAxis;
    }

    @Override
    public boolean equals(Object coordinates){
        if (this == coordinates) {
            return true;
        } else if (!(coordinates instanceof Coordinates other)) {
            return false;
        } else {
            return xAxis == other.xAxis
                    && yAxis == other.yAxis;
        }
    }

    /**
     * return a new coordinates object with same x and y
     */
    public Coordinates getCopy(){
        return new Coordinates(xAxis, yAxis);
    }

    @Override
    public String toString(){
        return String.format("(%s,%s)", xAxis, yAxis);
    }
}
