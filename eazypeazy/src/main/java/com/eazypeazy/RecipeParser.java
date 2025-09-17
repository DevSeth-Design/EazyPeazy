package com.eazypeazy;

import java.util.List;
import java.util.Map;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

/**
 * 
 * @author sethm 
 * DESCRIPTION: takes information from recipe.txt and returns
 *         recipe object
 *  Methods: RecipeReader(File F)
 */
public class RecipeParser {

    public static List<Recipe> recipeReader(File f) {
        try (FileInputStream fis = new FileInputStream(f)) {
            return recipeReader(fis);
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Read recipes from an InputStream (UTF-8).
     */
    public static List<Recipe> recipeReader(InputStream is) {

        List<Recipe> recipeList = new ArrayList<>();
        try (Scanner in = new Scanner(is, StandardCharsets.UTF_8.name())) {

            // takes info from .txt file and sets them to the appropriate variables
            while (in.hasNext()) {
                Recipe recipe = new Recipe();
                
                List<String> tags = new ArrayList<String>();
                Map<String, Double> ingredients = new HashMap<String, Double>();
                List<String> units = new ArrayList<String>();
                List<String> directions = new ArrayList<String>();
                String[] values = in.nextLine().split("\t");

                // trim values
                for (int vi = 0; vi < values.length; vi++) {
                    values[vi] = values[vi].trim();
                }

                // require at least 9 columns (up to protein)
                if (values.length < 9) continue;

                // skip header rows if they contain non-numeric column names
                if (values[0].equalsIgnoreCase("title") || values[4].equalsIgnoreCase("servings")) {
                    continue;
                }

                String title = values[0];
                String type = values.length > 1 ? values[1] : "";
                String prepTime = values.length > 2 ? values[2] : "";
                String cookTime = values.length > 3 ? values[3] : "";
                double servings;
                double calories;
                double fat;
                double carbs;
                double protein;
                try {
                    servings = Double.parseDouble(values[4]);
                    calories = Double.parseDouble(values[5]);
                    fat = Double.parseDouble(values[6]);
                    carbs = Double.parseDouble(values[7]);
                    protein = Double.parseDouble(values[8]);
                } catch (NumberFormatException nfe) {
                    // malformed numeric row (likely header), skip
                    continue;
                }

                recipe.setTitle(title);
                recipe.setType(type);
                recipe.setPrepTime(prepTime);
                recipe.setCookTime(cookTime);
                recipe.setServing(servings);
                recipe.setCalories(calories);
                recipe.setFat(fat);
                recipe.setCarbs(carbs);
                recipe.setProtein(protein);

                for (int i = 9; i < 20; i++) {
                    if (i < values.length) tags.add(values[i]); else tags.add("");
                }
                recipe.setTags(tags);

                // directions (column 20)
                if (values.length > 20) {
                    String[] values2 = values[20].split("&");
                    for (int i = 0; i < values2.length; i++) {
                        values2[i] = values2[i].trim();
                        directions.add(values2[i]);
                    }
                }

                recipe.setDirections(directions);

                // ingredients (column 21)
                if (values.length > 21) {
                    String [] values3 = values[21].split("&");
                    for (int i = 0; i < values3.length; i++) {
                        String [] values4 = values3[i].split(",");
                        if (values4.length >= 3) {
                            try {
                                ingredients.put(values4[0], Double.parseDouble(values4[1]));
                                units.add(values4[2]);
                            } catch (NumberFormatException nfe) {
                                // skip malformed ingredient
                            }
                        }
                    }
                }

                recipe.setIngredients(ingredients);
                recipe.setUnits(units);
                recipeList.add(recipe);
            }

            in.close();

        } catch (ArrayIndexOutOfBoundsException e) {

            System.err.println("Array index out of bounds: " + e);

            e.printStackTrace();

        } catch (NumberFormatException e) {

            e.printStackTrace();

        }
        return recipeList;
    }

    /**
     * Read recipes from a classpath resource. Pass either "/com/eazypeazy/Entree.txt" or
     * "com/eazypeazy/Entree.txt" or simply "Entree.txt" (will try under package).
     */
    public static List<Recipe> recipeReader(String resourceName) {
        String[] tries = new String[] { resourceName, "/" + resourceName,
                "/com/eazypeazy/" + resourceName, "com/eazypeazy/" + resourceName };
        for (String rn : tries) {
            InputStream is = RecipeParser.class.getResourceAsStream(rn);
            if (is != null) {
                return recipeReader(is);
            }
        }
        return new ArrayList<>();
    }

}
