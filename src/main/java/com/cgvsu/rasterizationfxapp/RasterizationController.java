package com.cgvsu.rasterizationfxapp;

import com.cgvsu.rasterization.CurveRasterizer;
import com.cgvsu.rasterization.LagrangeCurve;
import com.cgvsu.rasterization.PixelDrawer;
import com.cgvsu.rasterization.Rasterization;

import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public class RasterizationController {
    @FXML
    private AnchorPane anchorPane;

    @FXML
    private Canvas canvas;

    private final List<LagrangeCurve.Point> points =
            new ArrayList<>();

    @FXML
    private void initialize() {

        // Старые примеры растеризации:
        //
        // PixelDrawer pd =
        //         new FXPixelDrawer(
        //                 canvas.getGraphicsContext2D().getPixelWriter());
        //
        // Rasterization.drawRectangle(
        //         pd, 200, 300, 200, 100, 0xFFD2691E);
        //
        // Rasterization.drawRectangle(
        //         pd, 250, 250, 50, 200, 0xFF00FFFF);
        //
        // Rasterization.drawLineDDA(
        //         pd, 100, 100, 700, 200, 0xFF000000);

        /*
        canvas.setOnMouseMoved(mouseEvent -> {
            canvas.getGraphicsContext2D().clearRect(0, 0, 800, 700);

            PixelDrawer pd =
                    new FXPixelDrawer(
                            canvas.getGraphicsContext2D().getPixelWriter());

            // Rasterization.drawRectangle(
            //         pd, 0, 0, 800, 700, 0xFFFFFFF);

            // Rasterization.drawLineDDA(
            //         pd, 400, 300,
            //         (int) mouseEvent.getX(),
            //         (int) mouseEvent.getY(), 0xFF000000);

            // Rasterization.drawTriangel(
            //         pd,
            //         200, 200, 0xFFFF0000,
            //         500, 100, 0xFF00FF00,
            //         (int) mouseEvent.getX(),
            //         (int) mouseEvent.getY(), 0xFF0000FF);

            Rasterization.drawLineBresenham(
                    pd, 400, 300,
                    (int) mouseEvent.getX(),
                    (int) mouseEvent.getY(), 0xFF000000);
        });
        */

        canvas.widthProperty().bind(anchorPane.widthProperty());

        canvas.heightProperty().bind(Bindings.max(0, anchorPane.heightProperty().subtract(36)));

        canvas.widthProperty().addListener((observable, oldValue, newValue) -> redraw());

        canvas.heightProperty().addListener((observable, oldValue, newValue) -> redraw());

        canvas.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                points.add(new LagrangeCurve.Point(
                        event.getX(),
                        event.getY()));

                redraw();
            }
        });
    }

    @FXML
    private void clearPoints() {
        points.clear();
        redraw();
    }

    private void redraw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        if (points.size() >= 2) {
            LagrangeCurve curve = new LagrangeCurve(points);

            PixelDrawer pd =
                    new FXPixelDrawer(gc.getPixelWriter());

            CurveRasterizer.draw(
                    pd,
                    curve,
                    (int) canvas.getWidth(),
                    (int) canvas.getHeight(),
                    0xFF2457C5);
        }

        gc.setFill(Color.DARKRED);

        for (LagrangeCurve.Point point : points) {
            gc.fillOval(
                    point.x() - 4,
                    point.y() - 4,
                    8, 8);
        }
    }
}