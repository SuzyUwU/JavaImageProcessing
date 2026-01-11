import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.jfree.chart.*;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYBarRenderer;
import org.jfree.data.statistics.HistogramType;
import org.jfree.data.statistics.HistogramDataset;


public class ImageProcessor {
    private JFrame frame;
    private JLabel imageLabel;
    private BufferedImage img;
    private int boxSize = 50;
    private int boxX = 0, boxY = 0;
    private JScrollPane scrollPane;
    private JLabel resolutionLabel;
    private JLabel coordinateLabel;
    private JLabel boxCoordinateLabel;

    private String imageName = "images/image1.jpg";

    public ImageProcessor() {
        frame = new JFrame("Image Processor");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem inputImage = new JMenuItem("Input Image Name");
        inputImage.addActionListener(e -> promptImageName());
        fileMenu.add(inputImage);
        menuBar.add(fileMenu);

        resolutionLabel = new JLabel("Resolution: ");
        frame.add(resolutionLabel, BorderLayout.SOUTH);
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        coordinateLabel = new JLabel("Mouse X,Y: (0, 0)");
        boxCoordinateLabel = new JLabel("Box X,Y: (0, 0)");

        topPanel.add(coordinateLabel);
        topPanel.add(boxCoordinateLabel);

        JMenu Slicing = new JMenu("Bit-Plane Slicing");

        JMenuItem bitPlaneItem = new JMenuItem("Bit-Plane Slicing");
        bitPlaneItem.addActionListener(e -> applyBitPlaneSlicing());
        Slicing.add(bitPlaneItem);

        menuBar.add(Slicing);

        frame.add(topPanel, BorderLayout.NORTH);
        JMenu Basic = new JMenu("Basic Grayscale");
        JMenuItem negativeItem = new JMenuItem("Image Negative");
        negativeItem.addActionListener(e -> applyTransformation("Negative"));
        Basic.add(negativeItem);

        JMenuItem logTransformItem = new JMenuItem("Log Transform");
        logTransformItem.addActionListener(e -> applyTransformation("Log"));
        Basic.add(logTransformItem);

        JMenuItem powerLawItem = new JMenuItem("Power-Law Transform");
        powerLawItem.addActionListener(e -> applyTransformation("Power-Law"));
        Basic.add(powerLawItem);

        JMenuItem piecewiseItem = new JMenuItem("Piecewise-Linear Transform");
        piecewiseItem.addActionListener(e -> applyTransformation("Piecewise"));
        Basic.add(piecewiseItem);

        menuBar.add(Basic);

        JMenu extractMenu = new JMenu("Extract");
        String[] options = {"Red", "Green", "Blue", "Gray"};
        for (String option : options) {
            JMenuItem item = new JMenuItem("Extract " + option);
            item.addActionListener(e -> extractColor(option));
            extractMenu.add(item);
        }
        menuBar.add(extractMenu);

        JMenu settingsMenu = new JMenu("Settings");
        JMenuItem boxSizeItem = new JMenuItem("Set Box Size");
        boxSizeItem.addActionListener(e -> setBoxSize());
        settingsMenu.add(boxSizeItem);
        menuBar.add(settingsMenu);

        frame.setJMenuBar(menuBar);

        JMenu arithmeticMenu = new JMenu("Arithmetic Operations");

        JMenuItem subtractionItem = new JMenuItem("Image Subtraction");
        subtractionItem.addActionListener(e -> applyImageSubtraction());
        arithmeticMenu.add(subtractionItem);

        menuBar.add(arithmeticMenu);

        JMenu histogramMenu = new JMenu("Histogram Operations");

        JMenuItem equalizationItem = new JMenuItem("Histogram Equalization");
        equalizationItem.addActionListener(e -> applyHistogramEqualizationMenu());
        histogramMenu.add(equalizationItem);

        menuBar.add(histogramMenu);

        JMenu logicMenu = new JMenu("Logical Operations");

        String[] logicOps = {"AND", "OR", "XOR"};
        for (String op : logicOps) {
            JMenuItem item = new JMenuItem("Apply " + op);
            item.addActionListener(e -> applyLogicalOperationMenu(op));
            logicMenu.add(item);
        }

        menuBar.add(logicMenu);

        JMenu smoothingMenu = new JMenu("Smoothing");

        JMenuItem meanFilterItem = new JMenuItem("Apply Mean Filter");
        meanFilterItem.addActionListener(e -> applyMeanFilterMenu());
        smoothingMenu.add(meanFilterItem);

        menuBar.add(smoothingMenu);
        JMenuItem gaussianFilterItem = new JMenuItem("Apply Gaussian Filter");
        gaussianFilterItem.addActionListener(e -> applyGaussianFilterMenu());
        smoothingMenu.add(gaussianFilterItem);

        JMenuItem medianFilterItem = new JMenuItem("Apply Median Filter");
        medianFilterItem.addActionListener(e -> applyMedianFilterMenu());
        smoothingMenu.add(medianFilterItem);

        JMenu sharpeningMenu = new JMenu("Sharpening");

        JMenuItem laplacianItem = new JMenuItem("Apply Laplacian Filter");
        laplacianItem.addActionListener(e -> applyLaplacianFilterMenu());
        sharpeningMenu.add(laplacianItem);

        menuBar.add(sharpeningMenu);
        JMenuItem highBoostItem = new JMenuItem("Apply High-Boost Filter");
        highBoostItem.addActionListener(e -> applyHighBoostFilterMenu());
        sharpeningMenu.add(highBoostItem);

        JMenu colorMenu = new JMenu("Color Models");

        JMenuItem cmyItem = new JMenuItem("Convert to CMY");
        cmyItem.addActionListener(e -> {
            BufferedImage result = convertToCMY(img);
            displayTransformedImage(result, "CMY");
        });
        colorMenu.add(cmyItem);

        JMenuItem cmykItem = new JMenuItem("Convert to CMYK");
        cmykItem.addActionListener(e -> {
            BufferedImage result = convertToCMYK(img);
            displayTransformedImage(result, "CMYK");
        });
        colorMenu.add(cmykItem);

        menuBar.add(colorMenu);

        JMenuItem hsiItem = new JMenuItem("Convert to HSI");
        hsiItem.addActionListener(e -> {
            BufferedImage result = convertToHSI(img);
            displayTransformedImage(result, "HSI");
        });
        colorMenu.add(hsiItem);

        JMenuItem yuvItem = new JMenuItem("Convert to YUV");
        yuvItem.addActionListener(e -> {
            BufferedImage result = convertToYUV(img);
            displayTransformedImage(result, "YUV");
        });
        colorMenu.add(yuvItem);
        menuBar.add(colorMenu);

        JMenuItem ycbcrItem = new JMenuItem("Convert to YCbCr");
        ycbcrItem.addActionListener(e -> {
            BufferedImage result = convertToYCbCr(img);
            displayTransformedImage(result, "YCbCr");
        });
        colorMenu.add(ycbcrItem);

        JMenu channelMenu = new JMenu("Channels");

        JMenuItem hueItem = new JMenuItem("Extract Hue");
        hueItem.addActionListener(e -> displayTransformedImage(extractHueChannel(img), "Hue Channel"));
        channelMenu.add(hueItem);

        JMenuItem satItem = new JMenuItem("Extract Saturation");
        satItem.addActionListener(e -> displayTransformedImage(extractSaturationChannel(img), "Saturation Channel"));
        channelMenu.add(satItem);

        JMenuItem intItem = new JMenuItem("Extract Intensity");
        intItem.addActionListener(e -> displayTransformedImage(extractIntensityChannel(img), "Intensity Channel"));
        channelMenu.add(intItem);

        JMenuItem yItem = new JMenuItem("Extract Y (YUV)");
        yItem.addActionListener(e -> displayTransformedImage(extractYChannel(img), "Y Channel"));
        channelMenu.add(yItem);

        JMenuItem uItem = new JMenuItem("Extract U");
        uItem.addActionListener(e -> displayTransformedImage(extractUChannel(img), "U Channel"));
        channelMenu.add(uItem);

        JMenuItem vItem = new JMenuItem("Extract V");
        vItem.addActionListener(e -> displayTransformedImage(extractVChannel(img), "V Channel"));
        channelMenu.add(vItem);

        JMenuItem yCbCr_Y = new JMenuItem("Extract Y (YCbCr)");
        yCbCr_Y.addActionListener(e -> displayTransformedImage(extractYCbCrYChannel(img), "YCbCr - Y"));
        channelMenu.add(yCbCr_Y);

        JMenuItem cbItem = new JMenuItem("Extract Cb");
        cbItem.addActionListener(e -> displayTransformedImage(extractCbChannel(img), "Cb Channel"));
        channelMenu.add(cbItem);

        JMenuItem crItem = new JMenuItem("Extract Cr");
        crItem.addActionListener(e -> displayTransformedImage(extractCrChannel(img), "Cr Channel"));
        channelMenu.add(crItem);

        menuBar.add(channelMenu);

        JMenu morphMenu = new JMenu("Morphology");

        morphMenu.add(new JMenuItem("Binary Erosion")).addActionListener(e -> {
            BufferedImage result = binaryErosion(img);
            displayTransformedImage(result, "Binary Erosion");
        });
        morphMenu.add(new JMenuItem("Binary Dilation")).addActionListener(e -> {
            BufferedImage result = binaryDilation(img);
            displayTransformedImage(result, "Binary Dilation");
        });
        morphMenu.add(new JMenuItem("Grayscale Erosion")).addActionListener(e -> {
            BufferedImage result = grayscaleErosion(img);
            displayTransformedImage(result, "Grayscale Erosion");
        });
        morphMenu.add(new JMenuItem("Grayscale Dilation")).addActionListener(e -> {
            BufferedImage result = grayscaleDilation(img);
            displayTransformedImage(result, "Grayscale Dilation");
        });

        menuBar.add(morphMenu);

        morphMenu.add(new JMenuItem("Binary Opening")).addActionListener(e -> {
            BufferedImage result = binaryOpening(img);
            displayTransformedImage(result, "Binary Opening");
        });

        morphMenu.add(new JMenuItem("Binary Closing")).addActionListener(e -> {
            BufferedImage result = binaryClosing(img);
            displayTransformedImage(result, "Binary Closing");
        });

        morphMenu.add(new JMenuItem("Grayscale Opening")).addActionListener(e -> {
            BufferedImage result = grayscaleOpening(img);
            displayTransformedImage(result, "Grayscale Opening");
        });

        morphMenu.add(new JMenuItem("Grayscale Closing")).addActionListener(e -> {
            BufferedImage result = grayscaleClosing(img);
            displayTransformedImage(result, "Grayscale Closing");
        });

        loadImage();
        imageLabel = new JLabel(new ImageIcon(img)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (img != null) {
                    g.setColor(Color.BLUE);
                    g.drawRect(boxX, boxY, boxSize, boxSize);

                }
            }
        };
        imageLabel.setPreferredSize(new Dimension(img.getWidth(), img.getHeight()));
        imageLabel.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                boxX = e.getX() - boxSize / 2;
                boxY = e.getY() - boxSize / 2;

                // Prevent box from moving out of bounds
                boxX = Math.max(0, Math.min(boxX, img.getWidth() - (boxSize)/2));
                boxY = Math.max(0, Math.min(boxY, img.getHeight() - (boxSize)/2));

                int CoorBoxX = e.getX();
                int CoorBoxY = e.getY();

                imageLabel.repaint();
                boxCoordinateLabel.setText("Box X,Y: (" + CoorBoxX + ", " + CoorBoxY + ")");
            }
        });
        imageLabel.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int mouseX = e.getX();
                int mouseY = e.getY();

                coordinateLabel.setText("Mouse X,Y: (" + mouseX + ", " + mouseY + ")");
            }


            @Override
            public void mouseDragged(MouseEvent e) {
                boxX = e.getX() - boxSize / 2;
                boxY = e.getY() - boxSize / 2;
                imageLabel.repaint();
            }
            private void applyTransformation(String type) {
                if (img == null) return;

                BufferedImage transformedImage = null;

                switch (type) {
                    case "Negative":
                        transformedImage = applyImageNegative(img);
                        break;
                    case "Log":
                        String cValue = JOptionPane.showInputDialog(frame, "Enter value for c (e.g., 30):", "Log Transform", JOptionPane.PLAIN_MESSAGE);
                        double c = Double.parseDouble(cValue);
                        transformedImage = applyLogTransformation(img, c);
                        break;
                    case "Power-Law":
                        String gammaValue = JOptionPane.showInputDialog(frame, "Enter value for gamma (e.g., 0.5 or 2.0):", "Power-Law Transform", JOptionPane.PLAIN_MESSAGE);
                        double gamma = Double.parseDouble(gammaValue);
                        transformedImage = applyPowerLawTransformation(img, 1.0, gamma);
                        break;
                    case "Piecewise":
                        String r1Value = JOptionPane.showInputDialog(frame, "Enter r1:");
                        String s1Value = JOptionPane.showInputDialog(frame, "Enter s1:");
                        String r2Value = JOptionPane.showInputDialog(frame, "Enter r2:");
                        String s2Value = JOptionPane.showInputDialog(frame, "Enter s2:");
                        int r1 = Integer.parseInt(r1Value);
                        int s1 = Integer.parseInt(s1Value);
                        int r2 = Integer.parseInt(r2Value);
                        int s2 = Integer.parseInt(s2Value);
                        transformedImage = applyPiecewiseLinearTransformation(img, r1, s1, r2, s2);
                        break;
                }

                if (transformedImage != null) {
                    displayTransformedImage(transformedImage, type);
                }
            }
            private void displayTransformedImage(BufferedImage img, String title) {
                JFrame frame = new JFrame(title);
                frame.setSize(img.getWidth(), img.getHeight());

                JLabel label = new JLabel(new ImageIcon(img));
                JButton saveButton = new JButton("Save Image");

                saveButton.addActionListener(e -> saveImage(img, title));

                JPanel panel = new JPanel();
                panel.add(label);
                panel.add(saveButton);

                frame.add(panel);
                frame.setVisible(true);
            }

        });

        JPanel imagePanel = new JPanel(null);
        imageLabel.setBounds(0, 0, img.getWidth(), img.getHeight());
        imagePanel.add(imageLabel);
        imagePanel.setPreferredSize(new Dimension(img.getWidth(), img.getHeight()));

        scrollPane = new JScrollPane(imagePanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        frame.add(scrollPane, BorderLayout.CENTER);

        frame.setVisible(true);
    }
    private void applyHighBoostFilterMenu() {
        if (img == null) {
            JOptionPane.showMessageDialog(frame, "Please load an image first.");
            return;
        }

        String AValue = JOptionPane.showInputDialog(frame, "Enter boost factor (e.g., 1.5, 2.0, 3.0):");
        if (AValue != null) {
            try {
                float A = Float.parseFloat(AValue);
                if (A < 1) {
                    JOptionPane.showMessageDialog(frame, "Boost factor should be greater than or equal to 1.");
                    return;
                }

                BufferedImage result = applyHighBoostFilter(img, A);
                displayTransformedImage(result, "High-Boost Filter Result (A=" + A + ")");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Invalid input! Please enter a valid number (e.g., 1.5, 2.0, 3.0).");
            }
        }
    }
    private void applyLaplacianFilterMenu() {
        if (img == null) {
            JOptionPane.showMessageDialog(frame, "Please load an image first.");
            return;
        }

        BufferedImage result = applyLaplacianFilter(img);
        displayTransformedImage(result, "Laplacian Sharpening Result");
    }
    private void applyGaussianFilterMenu() {
        if (img == null) {
            JOptionPane.showMessageDialog(frame, "Please load an image first.");
            return;
        }

        BufferedImage result = applyGaussianFilter(img);
        displayTransformedImage(result, "Gaussian Smoothing Result");
    }
    private void applyMedianFilterMenu() {
        if (img == null) {
            JOptionPane.showMessageDialog(frame, "Please load an image first.");
            return;
        }

        String kernelSizeInput = JOptionPane.showInputDialog(frame, "Enter kernel size (odd number, e.g., 3, 5, 7):");
        if (kernelSizeInput != null) {
            try {
                int kernelSize = Integer.parseInt(kernelSizeInput);
                if (kernelSize % 2 == 0 || kernelSize < 3) {
                    JOptionPane.showMessageDialog(frame, "Please enter an odd number greater than 1.");
                    return;
                }

                BufferedImage result = applyMedianFilter(img, kernelSize);
                displayTransformedImage(result, "Median Filter Result (Kernel " + kernelSize + ")");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Invalid input! Please enter an odd number (e.g., 3, 5, 7).");
            }
        }
    }
    private void applyMeanFilterMenu() {
        if (img == null) {
            JOptionPane.showMessageDialog(frame, "Please load an image first.");
            return;
        }

        String kernelSizeInput = JOptionPane.showInputDialog(frame, "Enter kernel size (odd number, e.g., 3, 5, 7):");
        if (kernelSizeInput != null) {
            try {
                int kernelSize = Integer.parseInt(kernelSizeInput);
                if (kernelSize % 2 == 0 || kernelSize < 3) {
                    JOptionPane.showMessageDialog(frame, "Please enter an odd number greater than 1.");
                    return;
                }

                BufferedImage result = applyMeanFilter(img, kernelSize);
                displayTransformedImage(result, "Mean Filter Result (Kernel " + kernelSize + ")");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Invalid input! Please enter an odd number (e.g., 3, 5, 7).");
            }
        }
    }
    private void applyHistogramEqualizationMenu() {
        if (img == null) {
            JOptionPane.showMessageDialog(frame, "Please load an image first.");
            return;
        }

        BufferedImage result = applyHistogramEqualization(img);
        displayTransformedImage(result, "Histogram Equalization Result");
    }
    private void applyImageSubtraction() {
        if (img == null) {
            JOptionPane.showMessageDialog(frame, "Please load an image first.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Second Image for Subtraction");

        int userSelection = fileChooser.showOpenDialog(frame);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage img2 = ImageIO.read(fileChooser.getSelectedFile());
                BufferedImage result = subtractImages(img, img2);
                displayTransformedImage(result, "Image Subtraction Result");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(frame, "Error loading the second image!");
            }
        }
    }
    private void applyBitPlaneSlicing() {
        if (img == null) return;

        String bitPlaneInput = JOptionPane.showInputDialog(frame, "Enter bit-plane (0 to 7):");
        if (bitPlaneInput != null) {
            try {
                int bitPlane = Integer.parseInt(bitPlaneInput);
                if (bitPlane >= 0 && bitPlane <= 7) {
                    BufferedImage slicedImage = extractBitPlane(img, bitPlane);
                    displayTransformedImage(slicedImage, "Bit-Plane " + bitPlane);
                } else {
                    JOptionPane.showMessageDialog(frame, "Please enter a value between 0 and 7.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Invalid input! Please enter a number between 0 and 7.");
            }
        }
    }
    private void applyTransformation(String type) {
        if (img == null) return;

        BufferedImage transformedImage = null;

        switch (type) {
            case "Negative":
                transformedImage = applyImageNegative(img);
                break;
            case "Log":
                String cValue = JOptionPane.showInputDialog(frame, "Enter value for c (e.g., 30):", "Log Transform", JOptionPane.PLAIN_MESSAGE);
                double c = Double.parseDouble(cValue);
                transformedImage = applyLogTransformation(img, c);
                break;
            case "Power-Law":
                String gammaValue = JOptionPane.showInputDialog(frame, "Enter value for gamma (e.g., 0.5 or 2.0):", "Power-Law Transform", JOptionPane.PLAIN_MESSAGE);
                double gamma = Double.parseDouble(gammaValue);
                transformedImage = applyPowerLawTransformation(img, 1.0, gamma);
                break;
            case "Piecewise":
                String r1Value = JOptionPane.showInputDialog(frame, "Enter r1:");
                String s1Value = JOptionPane.showInputDialog(frame, "Enter s1:");
                String r2Value = JOptionPane.showInputDialog(frame, "Enter r2:");
                String s2Value = JOptionPane.showInputDialog(frame, "Enter s2:");
                int r1 = Integer.parseInt(r1Value);
                int s1 = Integer.parseInt(s1Value);
                int r2 = Integer.parseInt(r2Value);
                int s2 = Integer.parseInt(s2Value);
                transformedImage = applyPiecewiseLinearTransformation(img, r1, s1, r2, s2);
                break;
        }

        if (transformedImage != null) {
            displayTransformedImage(transformedImage, type);
        }
    }
    private void displayTransformedImage(BufferedImage img, String title) {
        JFrame frame = new JFrame(title);
        frame.setSize(img.getWidth(), img.getHeight());

        JLabel label = new JLabel(new ImageIcon(img));
        JButton saveButton = new JButton("Save Image");

        saveButton.addActionListener(e -> saveImage(img, title));

        JPanel panel = new JPanel();
        panel.add(label);
        panel.add(saveButton);

        frame.add(panel);
        frame.setVisible(true);
    }
    private void promptImageName() {
        String input = JOptionPane.showInputDialog(frame, "Enter image filename(example : 1, 2, 3, etc):");
        if (input != null && !input.trim().isEmpty()) {
            imageName = "images/image" + input + ".jpg";
            loadImage();

            imageLabel.setIcon(new ImageIcon(img));
            imageLabel.setBounds(0, 0, img.getWidth(), img.getHeight());
            imageLabel.setPreferredSize(new Dimension(img.getWidth(), img.getHeight()));
            imageLabel.revalidate();
            imageLabel.repaint();

            JPanel imagePanel = (JPanel) scrollPane.getViewport().getView();
            imagePanel.setPreferredSize(new Dimension(img.getWidth(), img.getHeight()));
            imagePanel.revalidate();
            imagePanel.repaint();

            scrollPane.revalidate();
            scrollPane.repaint();
        }
    }
    private void setBoxSize() {
        String input = JOptionPane.showInputDialog(frame, "Enter box size:", boxSize);
        if (input != null && !input.trim().isEmpty()) {
            try {
                int newSize = Integer.parseInt(input);
                if (newSize > 0) {
                    boxSize = newSize;
                    imageLabel.repaint();
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(frame, "Invalid size!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    private void loadImage() {
        try {
            img = ImageIO.read(new File(imageName));
            if (img != null) {
                resolutionLabel.setText("Resolution: " + img.getWidth() + " x " + img.getHeight());
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame, "Image not found!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void extractColor(String color) {
        if (img == null) return;

        int[][] colorMatrix = new int[boxSize][boxSize];
        int[] histogram = new int[256];

        // Create a new BufferedImage to store the extracted color channel
        BufferedImage extractedImage = new BufferedImage(boxSize, boxSize, BufferedImage.TYPE_INT_RGB);
        BufferedImage extractedImageC = new BufferedImage(boxSize, boxSize, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < boxSize; y++) {
            for (int x = 0; x < boxSize; x++) {
                int px = Math.min(boxX + x, img.getWidth() - 1);
                int py = Math.min(boxY + y, img.getHeight() - 1);
                int rgb = img.getRGB(px, py);
                int red = (rgb >> 16) & 0xFF;
                int green = (rgb >> 8) & 0xFF;
                int blue = rgb & 0xFF;
                int value = 0;

                // Extract the selected color
                if (color.equals("Red")) value = red;
                else if (color.equals("Green")) value = green;
                else if (color.equals("Blue")) value = blue;
                else if (color.equals("Gray")) value = (red + green + blue) / 3;

                colorMatrix[y][x] = value;
                histogram[value]++;

                // Set the extracted color in a new image
                int newRGB = 0;
                int newRGBC = 0;
                if (color.equals("Red")) {
                    newRGB = new Color(value, value, value).getRGB();
                    newRGBC = new Color(value, 0, 0).getRGB();
                } else if (color.equals("Green")) {
                    newRGB = new Color(value, value, value).getRGB();
                    newRGBC = new Color(0, value, 0).getRGB();
                } else if (color.equals("Blue")) {
                    newRGB = new Color(value, value, value).getRGB();
                    newRGBC = new Color(0, value, 0).getRGB();
                } else if (color.equals("Gray")) {
                    newRGB = new Color(value, value, value).getRGB();
                }

                extractedImage.setRGB(x, y, newRGB);
                extractedImageC.setRGB(x, y, newRGBC);
            }
        }

        displayColorMatrix(colorMatrix, color);
        displayHistogram(histogram, color);
        displayExtractedImage(extractedImage, color);
        displayExtractedImageColor(extractedImageC, color);
    }
    private void applyLogicalOperationMenu(String operation) {
        if (img == null) {
            JOptionPane.showMessageDialog(frame, "Please load an image first.");
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Second Image for " + operation);

        int userSelection = fileChooser.showOpenDialog(frame);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try {
                BufferedImage img2 = ImageIO.read(fileChooser.getSelectedFile());
                BufferedImage result = applyLogicalOperation(img, img2, operation);
                displayTransformedImage(result, "Logical Operation - " + operation);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(frame, "Error loading the second image!");
            }
        }
    }
    private void displayExtractedImage(BufferedImage img, String color) {
        JFrame frame = new JFrame(color + " Extracted Image");
        frame.setSize(boxSize + 100, boxSize + 100);

        JLabel label = new JLabel(new ImageIcon(img));
        JButton saveButton = new JButton("Save Image");

        saveButton.addActionListener(e -> saveImage(img, color)); // Button to save image

        JPanel panel = new JPanel();
        panel.add(label);
        panel.add(saveButton);

        frame.add(panel);
        frame.setVisible(true);
    }
    private void displayExtractedImageColor(BufferedImage img, String color) {
        JFrame frame = new JFrame(color + " Extracted Image");
        frame.setSize(boxSize + 100, boxSize + 100);

        JLabel label = new JLabel(new ImageIcon(img));
        JButton saveButton = new JButton("Save Image");

        saveButton.addActionListener(e -> saveImage(img, color)); // Button to save image

        JPanel panel = new JPanel();
        panel.add(label);
        panel.add(saveButton);

        frame.add(panel);
        frame.setVisible(true);
    }
    private void saveImage(BufferedImage img, String color) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Extracted " + color + " Image");
        fileChooser.setSelectedFile(new File(color + "_Extracted.png")); // Default filename

        int userSelection = fileChooser.showSaveDialog(null);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            try {
                ImageIO.write(img, "png", fileToSave);
                JOptionPane.showMessageDialog(null, "Image saved successfully!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, "Error saving image: " + e.getMessage());
            }
        }
    }
    private void displayColorMatrix(int[][] matrix, String color) {
        JFrame outputFrame = new JFrame(color + " Output");
        outputFrame.setSize(1280, 900);
        JTextArea textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 10));
        for (int[] row : matrix) {
            for (int value : row) {
                textArea.append(String.format("%3d ", value));
            }
            textArea.append("\n");
        }
        outputFrame.add(new JScrollPane(textArea));
        outputFrame.setVisible(true);
    }
    private BufferedImage applyImageNegative(BufferedImage img) {
        BufferedImage result = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = 255 - ((rgb >> 16) & 0xFF);
                int g = 255 - ((rgb >> 8) & 0xFF);
                int b = 255 - (rgb & 0xFF);
                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }
    private BufferedImage applyLogTransformation(BufferedImage img, double c) {
        BufferedImage result = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (int) (c * Math.log(1 + ((rgb >> 16) & 0xFF)));
                int g = (int) (c * Math.log(1 + ((rgb >> 8) & 0xFF)));
                int b = (int) (c * Math.log(1 + (rgb & 0xFF)));
                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }
    private BufferedImage applyPowerLawTransformation(BufferedImage img, double c, double gamma) {
        BufferedImage result = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (int) (c * Math.pow(((rgb >> 16) & 0xFF), gamma));
                int g = (int) (c * Math.pow(((rgb >> 8) & 0xFF), gamma));
                int b = (int) (c * Math.pow((rgb & 0xFF), gamma));
                r = Math.min(255, Math.max(0, r));
                g = Math.min(255, Math.max(0, g));
                b = Math.min(255, Math.max(0, b));
                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }
    private BufferedImage applyPiecewiseLinearTransformation(BufferedImage img, int r1, int s1, int r2, int s2) {
        BufferedImage result = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                r = piecewiseTransform(r, r1, s1, r2, s2);
                g = piecewiseTransform(g, r1, s1, r2, s2);
                b = piecewiseTransform(b, r1, s1, r2, s2);

                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }
    private int piecewiseTransform(int r, int r1, int s1, int r2, int s2) {
        if (r < r1) {
            return (s1 / r1) * r;
        } else if (r >= r1 && r <= r2) {
            return ((s2 - s1) / (r2 - r1)) * (r - r1) + s1;
        } else {
            return ((255 - s2) / (255 - r2)) * (r - r2) + s2;
        }
    }
    private void displayHistogram(int[] histogram, String color) {
        HistogramDataset dataset = new HistogramDataset();
        dataset.setType(HistogramType.FREQUENCY);

        // Convert histogram array to a list of intensity values
        int totalPixels = 0;
        for (int count : histogram) {
            totalPixels += count;
        }

        double[] values = new double[totalPixels];
        int index = 0;
        for (int i = 0; i < histogram.length; i++) {
            for (int j = 0; j < histogram[i]; j++) {
                values[index++] = i; // Assign pixel intensity
            }
        }

        dataset.addSeries(color, values, 256); // 256 bins for 256 grayscale levels

        JFreeChart chart = ChartFactory.createHistogram(
                color + " Histogram", "Intensity", "Frequency",
                dataset, PlotOrientation.VERTICAL, false, false, false
        );

        // Customize color
        XYPlot plot = (XYPlot) chart.getPlot();
        XYBarRenderer renderer = (XYBarRenderer) plot.getRenderer();

        // Set bar color based on the extracted color
        if (color.equals("Red")) {
            renderer.setSeriesPaint(0, Color.RED);
        } else if (color.equals("Green")) {
            renderer.setSeriesPaint(0, Color.GREEN);
        } else if (color.equals("Blue")) {
            renderer.setSeriesPaint(0, Color.BLUE);
        } else {
            renderer.setSeriesPaint(0, Color.GRAY); // Default for grayscale
        }

        JFrame frame = new JFrame(color + " Histogram");
        frame.add(new ChartPanel(chart));
        frame.setSize(500, 400);
        frame.setVisible(true);
    }
    private BufferedImage extractBitPlane(BufferedImage img, int bitPlane) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = img.getRGB(x, y);
                int gray = (rgb >> 16) & 0xFF; // Convert to grayscale
                int bitValue = (gray >> bitPlane) & 1; // Extract the specific bit
                int newPixel = bitValue * 255; // Convert 0/1 to black/white
                int newRGB = (newPixel << 16) | (newPixel << 8) | newPixel;
                result.setRGB(x, y, newRGB);
            }
        }

        return result;
    }
    private BufferedImage subtractImages(BufferedImage img1, BufferedImage img2) {
        int width = Math.min(img1.getWidth(), img2.getWidth());
        int height = Math.min(img1.getHeight(), img2.getHeight());
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb1 = img1.getRGB(x, y);
                int rgb2 = img2.getRGB(x, y);

                int r1 = (rgb1 >> 16) & 0xFF;
                int g1 = (rgb1 >> 8) & 0xFF;
                int b1 = rgb1 & 0xFF;

                int r2 = (rgb2 >> 16) & 0xFF;
                int g2 = (rgb2 >> 8) & 0xFF;
                int b2 = rgb2 & 0xFF;

                int r = Math.max(0, r1 - r2);
                int g = Math.max(0, g1 - g2);
                int b = Math.max(0, b1 - b2);

                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }
    private BufferedImage applyLogicalOperation(BufferedImage img1, BufferedImage img2, String operation) {
        int width = Math.min(img1.getWidth(), img2.getWidth());
        int height = Math.min(img1.getHeight(), img2.getHeight());
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb1 = img1.getRGB(x, y);
                int rgb2 = img2.getRGB(x, y);

                int r1 = (rgb1 >> 16) & 0xFF;
                int g1 = (rgb1 >> 8) & 0xFF;
                int b1 = rgb1 & 0xFF;

                int r2 = (rgb2 >> 16) & 0xFF;
                int g2 = (rgb2 >> 8) & 0xFF;
                int b2 = rgb2 & 0xFF;

                int r = 0, g = 0, b = 0;

                switch (operation) {
                    case "AND":
                        r = r1 & r2;
                        g = g1 & g2;
                        b = b1 & b2;
                        break;
                    case "OR":
                        r = r1 | r2;
                        g = g1 | g2;
                        b = b1 | b2;
                        break;
                    case "XOR":
                        r = r1 ^ r2;
                        g = g1 ^ g2;
                        b = b1 ^ b2;
                        break;
                }

                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }
    private BufferedImage applyHistogramEqualization(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);

        int[] histogram = new int[256];
        int[] cumulativeHistogram = new int[256];
        int[] equalizedValues = new int[256];

        // Calculate Histogram
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = img.getRGB(x, y) & 0xFF;
                histogram[rgb]++;
            }
        }

        // Compute Cumulative Histogram
        cumulativeHistogram[0] = histogram[0];
        for (int i = 1; i < 256; i++) {
            cumulativeHistogram[i] = cumulativeHistogram[i - 1] + histogram[i];
        }

        // Normalize histogram values
        int totalPixels = width * height;
        for (int i = 0; i < 256; i++) {
            equalizedValues[i] = (cumulativeHistogram[i] * 255) / totalPixels;
        }

        // Apply Transformation
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int oldGray = img.getRGB(x, y) & 0xFF;
                int newGray = equalizedValues[oldGray];
                int newRGB = (newGray << 16) | (newGray << 8) | newGray;
                result.setRGB(x, y, newRGB);
            }
        }

        return result;
    }
    private BufferedImage applyMeanFilter(BufferedImage img, int kernelSize) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int pad = kernelSize / 2; // Padding to handle borders
        float kernelValue = 1.0f / (kernelSize * kernelSize);

        for (int y = pad; y < height - pad; y++) {
            for (int x = pad; x < width - pad; x++) {
                int sumR = 0, sumG = 0, sumB = 0;

                for (int ky = -pad; ky <= pad; ky++) {
                    for (int kx = -pad; kx <= pad; kx++) {
                        int rgb = img.getRGB(x + kx, y + ky);
                        sumR += (rgb >> 16) & 0xFF;
                        sumG += (rgb >> 8) & 0xFF;
                        sumB += rgb & 0xFF;
                    }
                }

                int r = Math.min(255, Math.max(0, (int) (sumR * kernelValue)));
                int g = Math.min(255, Math.max(0, (int) (sumG * kernelValue)));
                int b = Math.min(255, Math.max(0, (int) (sumB * kernelValue)));

                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }

        return result;
    }
    private BufferedImage applyGaussianFilter(BufferedImage img) {
        float[][] gaussianKernel = {
                {1/16f, 2/16f, 1/16f},
                {2/16f, 4/16f, 2/16f},
                {1/16f, 2/16f, 1/16f}
        };

        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int kernelSize = 3;
        int pad = kernelSize / 2;

        for (int y = pad; y < height - pad; y++) {
            for (int x = pad; x < width - pad; x++) {
                float sumR = 0, sumG = 0, sumB = 0;

                for (int ky = -pad; ky <= pad; ky++) {
                    for (int kx = -pad; kx <= pad; kx++) {
                        int rgb = img.getRGB(x + kx, y + ky);
                        int r = (rgb >> 16) & 0xFF;
                        int g = (rgb >> 8) & 0xFF;
                        int b = rgb & 0xFF;

                        sumR += r * gaussianKernel[ky + pad][kx + pad];
                        sumG += g * gaussianKernel[ky + pad][kx + pad];
                        sumB += b * gaussianKernel[ky + pad][kx + pad];
                    }
                }

                int r = Math.min(255, Math.max(0, Math.round(sumR)));
                int g = Math.min(255, Math.max(0, Math.round(sumG)));
                int b = Math.min(255, Math.max(0, Math.round(sumB)));

                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }
    private void sortArray(int[] arr) {
        int n = arr.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (arr[j] > arr[j + 1]) {
                    int temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                }
            }
        }
    }
    private BufferedImage applyMedianFilter(BufferedImage img, int kernelSize) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int pad = kernelSize / 2;
        int[] rWindow = new int[kernelSize * kernelSize];
        int[] gWindow = new int[kernelSize * kernelSize];
        int[] bWindow = new int[kernelSize * kernelSize];

        for (int y = pad; y < height - pad; y++) {
            for (int x = pad; x < width - pad; x++) {
                int index = 0;

                for (int ky = -pad; ky <= pad; ky++) {
                    for (int kx = -pad; kx <= pad; kx++) {
                        int rgb = img.getRGB(x + kx, y + ky);
                        rWindow[index] = (rgb >> 16) & 0xFF;
                        gWindow[index] = (rgb >> 8) & 0xFF;
                        bWindow[index] = rgb & 0xFF;
                        index++;
                    }
                }

                sortArray(rWindow);
                sortArray(gWindow);
                sortArray(bWindow);

                int r = rWindow[rWindow.length / 2];
                int g = gWindow[gWindow.length / 2];
                int b = bWindow[bWindow.length / 2];

                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }

        return result;
    }
    private BufferedImage applyLaplacianFilter(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        int[][] kernel = {
                { 0, -1,  0 },
                {-1,  4, -1 },
                { 0, -1,  0 }
        };

        int kernelSize = 3;
        int pad = kernelSize / 2;

        for (int y = pad; y < height - pad; y++) {
            for (int x = pad; x < width - pad; x++) {
                int sumR = 0, sumG = 0, sumB = 0;

                for (int ky = -pad; ky <= pad; ky++) {
                    for (int kx = -pad; kx <= pad; kx++) {
                        int rgb = img.getRGB(x + kx, y + ky);
                        int r = (rgb >> 16) & 0xFF;
                        int g = (rgb >> 8) & 0xFF;
                        int b = rgb & 0xFF;

                        sumR += r * kernel[ky + pad][kx + pad];
                        sumG += g * kernel[ky + pad][kx + pad];
                        sumB += b * kernel[ky + pad][kx + pad];
                    }
                }

                int r = Math.min(255, Math.max(0, sumR));
                int g = Math.min(255, Math.max(0, sumG));
                int b = Math.min(255, Math.max(0, sumB));

                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }
    private BufferedImage applyHighBoostFilter(BufferedImage img, float A) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage blurred = applyGaussianFilter(img);
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int origRGB = img.getRGB(x, y);
                int blurRGB = blurred.getRGB(x, y);

                int r = (int) ((A * ((origRGB >> 16) & 0xFF)) - ((blurRGB >> 16) & 0xFF));
                int g = (int) ((A * ((origRGB >> 8) & 0xFF)) - ((blurRGB >> 8) & 0xFF));
                int b = (int) ((A * (origRGB & 0xFF)) - (blurRGB & 0xFF));

                r = Math.min(255, Math.max(0, r));
                g = Math.min(255, Math.max(0, g));
                b = Math.min(255, Math.max(0, b));

                int newRGB = (r << 16) | (g << 8) | b;
                result.setRGB(x, y, newRGB);
            }
        }
        return result;
    }
    public BufferedImage convertToCMY(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage cmyImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = new Color(image.getRGB(x, y));
                float r = color.getRed() / 255f;
                float g = color.getGreen() / 255f;
                float b = color.getBlue() / 255f;

                int c = (int) ((1 - r) * 255);
                int m = (int) ((1 - g) * 255);
                int yC = (int) ((1 - b) * 255);

                Color cmyColor = new Color(c, m, yC);
                cmyImage.setRGB(x, y, cmyColor.getRGB());
            }
        }
        return cmyImage;
    }
    public BufferedImage convertToCMYK(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage cmykImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = new Color(image.getRGB(x, y));
                float r = color.getRed() / 255f;
                float g = color.getGreen() / 255f;
                float b = color.getBlue() / 255f;

                float k = 1 - Math.max(r, Math.max(g, b));
                float c = (1 - r - k) / (1 - k + 0.00001f);
                float m = (1 - g - k) / (1 - k + 0.00001f);
                float yC = (1 - b - k) / (1 - k + 0.00001f);

                int rc = (int) ((1 - c) * 255);
                int gm = (int) ((1 - m) * 255);
                int yb = (int) ((1 - yC) * 255);

                Color cmykColor = new Color(rc, gm, yb);
                cmykImage.setRGB(x, y, cmykColor.getRGB());
            }
        }
        return cmykImage;
    }
    private BufferedImage convertToHSI(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage hsiImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = new Color(image.getRGB(x, y));
                double r = color.getRed() / 255.0;
                double g = color.getGreen() / 255.0;
                double b = color.getBlue() / 255.0;

                double numerator = 0.5 * ((r - g) + (r - b));
                double denominator = Math.sqrt((r - g)*(r - g) + (r - b)*(g - b));
                double theta = Math.acos(numerator / (denominator + 1e-6)); // avoid division by 0

                double H = b <= g ? theta : (2 * Math.PI - theta);
                H = Math.toDegrees(H); // Convert radian to degree
                double minRGB = Math.min(r, Math.min(g, b));
                double S = 1 - (3 * minRGB / (r + g + b + 1e-6)); // avoid division by 0
                double I = (r + g + b) / 3;

                // Map H, S, I to RGB-like grayscale visualization
                int hVal = (int)(H / 360 * 255);
                int sVal = (int)(S * 255);
                int iVal = (int)(I * 255);

                // For visualization you can display H, S, I as RGB components
                Color hsiColor = new Color(clamp(hVal), clamp(sVal), clamp(iVal));
                hsiImage.setRGB(x, y, hsiColor.getRGB());
            }
        }
        return hsiImage;
    }
    private BufferedImage convertToYUV(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage yuvImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = new Color(image.getRGB(x, y));
                double r = color.getRed() / 255.0;
                double g = color.getGreen() / 255.0;
                double b = color.getBlue() / 255.0;

                double Y = 0.299 * r + 0.587 * g + 0.114 * b;
                double U = -0.14713 * r - 0.28886 * g + 0.436 * b;
                double V = 0.615 * r - 0.51499 * g - 0.10001 * b;

                int yVal = (int)(Y * 255);
                int uVal = (int)((U + 0.436) / (2 * 0.436) * 255); // Normalize U [-0.436, 0.436] → [0, 255]
                int vVal = (int)((V + 0.615) / (2 * 0.615) * 255); // Normalize V [-0.615, 0.615] → [0, 255]

                Color yuvColor = new Color(clamp(yVal), clamp(uVal), clamp(vVal));
                yuvImage.setRGB(x, y, yuvColor.getRGB());
            }
        }
        return yuvImage;
    }
    private BufferedImage convertToYCbCr(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage ycbcrImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = new Color(image.getRGB(x, y));
                double r = color.getRed() / 255.0;
                double g = color.getGreen() / 255.0;
                double b = color.getBlue() / 255.0;

                // Apply BT.601 matrix
                double Y  = 65.481 * r + 128.553 * g + 24.966 * b;
                double Cb = -37.797 * r - 74.203 * g + 112.0 * b;
                double Cr = 112.0 * r - 93.786 * g - 18.214 * b;

                // Normalize to 0–255 (clamp for safety)
                int yVal = clamp((int)Y);
                int cbVal = clamp((int)(Cb + 128));  // Offset to make values fit display range
                int crVal = clamp((int)(Cr + 128));

                Color ycbcrColor = new Color(yVal, cbVal, crVal);
                ycbcrImage.setRGB(x, y, ycbcrColor.getRGB());
            }
        }

        return ycbcrImage;
    }
    private int clamp(int val) {
        return Math.max(0, Math.min(255, val));
    }
    private BufferedImage extractHueChannel(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color color = new Color(img.getRGB(x, y));
                double r = color.getRed() / 255.0;
                double g = color.getGreen() / 255.0;
                double b = color.getBlue() / 255.0;

                double theta = Math.acos(
                        (0.5 * ((r - g) + (r - b))) /
                                (Math.sqrt((r - g) * (r - g) + (r - b) * (g - b)) + 1e-6)
                );
                double H = (b <= g) ? theta : (2 * Math.PI - theta);
                int hVal = (int)(Math.toDegrees(H) / 360 * 255);

                Color hColor = new Color(hVal, hVal, hVal);
                result.setRGB(x, y, hColor.getRGB());
            }
        }

        return result;
    }
    private BufferedImage extractSaturationChannel(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color color = new Color(img.getRGB(x, y));
                double r = color.getRed() / 255.0;
                double g = color.getGreen() / 255.0;
                double b = color.getBlue() / 255.0;
                double min = Math.min(r, Math.min(g, b));
                double S = 1 - (3 * min / (r + g + b + 1e-6));
                int sVal = (int)(S * 255);

                Color sColor = new Color(sVal, sVal, sVal);
                result.setRGB(x, y, sColor.getRGB());
            }
        }

        return result;
    }
    private BufferedImage extractIntensityChannel(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color color = new Color(img.getRGB(x, y));
                int intensity = (color.getRed() + color.getGreen() + color.getBlue()) / 3;
                Color iColor = new Color(intensity, intensity, intensity);
                result.setRGB(x, y, iColor.getRGB());
            }
        }

        return result;
    }
    private BufferedImage extractYChannel(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = new Color(img.getRGB(x, y));
                double r = c.getRed() / 255.0;
                double g = c.getGreen() / 255.0;
                double b = c.getBlue() / 255.0;

                int yVal = (int)((0.299 * r + 0.587 * g + 0.114 * b) * 255);
                result.setRGB(x, y, new Color(yVal, yVal, yVal).getRGB());
            }
        }

        return result;
    }
    private BufferedImage extractUChannel(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = new Color(img.getRGB(x, y));
                double r = c.getRed() / 255.0;
                double g = c.getGreen() / 255.0;
                double b = c.getBlue() / 255.0;

                double U = -0.14713 * r - 0.28886 * g + 0.436 * b;
                int uVal = (int)(((U + 0.436) / (2 * 0.436)) * 255); // Normalize to [0–255]
                result.setRGB(x, y, new Color(uVal, uVal, uVal).getRGB());
            }
        }

        return result;
    }
    private BufferedImage extractVChannel(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = new Color(img.getRGB(x, y));
                double r = c.getRed() / 255.0;
                double g = c.getGreen() / 255.0;
                double b = c.getBlue() / 255.0;

                double V = 0.615 * r - 0.51499 * g - 0.10001 * b;
                int vVal = (int)(((V + 0.615) / (2 * 0.615)) * 255);
                result.setRGB(x, y, new Color(vVal, vVal, vVal).getRGB());
            }
        }

        return result;
    }
    private BufferedImage extractYCbCrYChannel(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = new Color(img.getRGB(x, y));
                double r = c.getRed() / 255.0;
                double g = c.getGreen() / 255.0;
                double b = c.getBlue() / 255.0;

                int Y = (int)((65.481 * r + 128.553 * g + 24.966 * b));
                Y = Math.max(0, Math.min(255, Y));
                result.setRGB(x, y, new Color(Y, Y, Y).getRGB());
            }
        }
        return result;
    }
    private BufferedImage extractCbChannel(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = new Color(img.getRGB(x, y));
                double r = c.getRed() / 255.0;
                double g = c.getGreen() / 255.0;
                double b = c.getBlue() / 255.0;

                int Cb = (int)((-37.797 * r - 74.203 * g + 112.0 * b) + 128);
                Cb = Math.max(0, Math.min(255, Cb));
                result.setRGB(x, y, new Color(Cb, Cb, Cb).getRGB());
            }
        }
        return result;
    }
    private BufferedImage extractCrChannel(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        BufferedImage result = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = new Color(img.getRGB(x, y));
                double r = c.getRed() / 255.0;
                double g = c.getGreen() / 255.0;
                double b = c.getBlue() / 255.0;

                int Cr = (int)((112.0 * r - 93.786 * g - 18.214 * b) + 128);
                Cr = Math.max(0, Math.min(255, Cr));
                result.setRGB(x, y, new Color(Cr, Cr, Cr).getRGB());
            }
        }
        return result;
    }

    public BufferedImage binarizeImage(BufferedImage image, int threshold) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage binary = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_BINARY);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = new Color(image.getRGB(x, y));
                int gray = (color.getRed() + color.getGreen() + color.getBlue()) / 3;
                int binaryColor = (gray < threshold) ? 0 : 255;
                binary.setRGB(x, y, new Color(binaryColor, binaryColor, binaryColor).getRGB());
            }
        }
        return binary;
    }

    public BufferedImage binaryDilation(BufferedImage image) {
        BufferedImage binary = binarizeImage(image, 128);
        int width = binary.getWidth();
        int height = binary.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_BINARY);

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                boolean anyWhite = false;
                for (int j = -1; j <= 1; j++) {
                    for (int i = -1; i <= 1; i++) {
                        int pixel = new Color(binary.getRGB(x + i, y + j)).getRed();
                        if (pixel == 255) {
                            anyWhite = true;
                            break;
                        }
                    }
                }
                int value = anyWhite ? 255 : 0;
                output.setRGB(x, y, new Color(value, value, value).getRGB());
            }
        }
        return output;
    }
    public BufferedImage grayscaleDilation(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                int maxR = 0, maxG = 0, maxB = 0;
                for (int j = -1; j <= 1; j++) {
                    for (int i = -1; i <= 1; i++) {
                        Color c = new Color(image.getRGB(x + i, y + j));
                        maxR = Math.max(maxR, c.getRed());
                        maxG = Math.max(maxG, c.getGreen());
                        maxB = Math.max(maxB, c.getBlue());
                    }
                }
                output.setRGB(x, y, new Color(maxR, maxG, maxB).getRGB());
            }
        }
        return output;
    }
    public BufferedImage binaryErosion(BufferedImage image) {
        BufferedImage binary = binarizeImage(image, 128);
        int width = binary.getWidth();
        int height = binary.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_BINARY);

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                boolean allWhite = true;
                for (int j = -1; j <= 1; j++) {
                    for (int i = -1; i <= 1; i++) {
                        int pixel = new Color(binary.getRGB(x + i, y + j)).getRed();
                        if (pixel == 0) {
                            allWhite = false;
                            break;
                        }
                    }
                }
                int value = allWhite ? 255 : 0;
                output.setRGB(x, y, new Color(value, value, value).getRGB());
            }
        }
        return output;
    }
    public BufferedImage grayscaleErosion(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                int minR = 255, minG = 255, minB = 255;
                for (int j = -1; j <= 1; j++) {
                    for (int i = -1; i <= 1; i++) {
                        Color c = new Color(image.getRGB(x + i, y + j));
                        minR = Math.min(minR, c.getRed());
                        minG = Math.min(minG, c.getGreen());
                        minB = Math.min(minB, c.getBlue());
                    }
                }
                output.setRGB(x, y, new Color(minR, minG, minB).getRGB());
            }
        }
        return output;
    }

    public BufferedImage binaryOpening(BufferedImage image) {
        BufferedImage eroded = binaryErosion(image);
        return binaryDilation(eroded);
    }
    public BufferedImage grayscaleOpening(BufferedImage image) {
        BufferedImage eroded = grayscaleErosion(image);
        return grayscaleDilation(eroded);
    }
    public BufferedImage binaryClosing(BufferedImage image) {
        BufferedImage dilated = binaryDilation(image);
        return binaryErosion(dilated);
    }
    public BufferedImage grayscaleClosing(BufferedImage image) {
        BufferedImage dilated = grayscaleDilation(image);
        return grayscaleErosion(dilated);
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(ImageProcessor::new);
    }
}