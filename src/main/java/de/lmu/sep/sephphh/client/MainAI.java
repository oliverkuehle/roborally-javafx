package de.lmu.sep.sephphh.client;

import de.lmu.sep.sephphh.client.model.GlobalOptions;
import de.lmu.sep.sephphh.client.viewModel.jfxApplication.PrimaryStageAI;

public class MainAI {

    public static void main(String[] args) {
        GlobalOptions.getInstance().setAi(true);
        PrimaryStageAI.createGUI();
    }

}
