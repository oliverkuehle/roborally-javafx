package de.lmu.sep.sephphh.server.gamelogic.player;

/**
 * manages the energy of a player
 *
 * @author Tobias
 */
public class Energy {
    private int energyLevel;

    public Energy() {
        this.energyLevel = 5;
    }

    /**
     * Adds one Energy to the player
     */
    public void addEnergy() {
        energyLevel++;
    }

    /**
     * Removes the amount of Energy from the Player
     *
     * @param amount should be a positive Integer
     */
    public void takeEnergy(int amount) {
        energyLevel -= amount;
    }

    /**
     * return the amount of energy cubes the player has
     */
    public int getEnergyLevel() {
        return energyLevel;
    }
}
