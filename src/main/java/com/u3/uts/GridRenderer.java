package com.u3.uts;

import com.u3.model.Grid;


public class GridRenderer {


    public String render(Grid grid) {
        StringBuilder sb = new StringBuilder();
        sb.append("    1 2 3 4 5 6 7 8 9\n");

        for (int row = 0; row < Grid.SIZE; row++) {
            char rowLabel = (char) ('A' + row);
            sb.append("  ").append(rowLabel).append(' ');

            for (int col = 0; col < Grid.SIZE; col++) {
                sb.append(grid.getCell(row, col).toString());
                if (col < Grid.SIZE - 1) {
                    sb.append(' ');
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
