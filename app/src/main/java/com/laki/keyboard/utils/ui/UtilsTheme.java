package com.laki.keyboard.utils.ui;

import com.laki.keyboard.models.ThemeModel;
import com.laki.keyboard.utils.Variables;

import java.util.ArrayList;
import java.util.List;

public class UtilsTheme {

    public static List<ThemeModel> getDefaultThemes() {
        List<ThemeModel> list = new ArrayList<>();
        list.add(new ThemeModel(Variables.COLOR_DEFAULT_BG, Variables.COLOR_DEFAULT_KEY, Variables.COLOR_DEFAULT_TEXT));
        list.add(new ThemeModel("#F1F3F4", "#FFFFFF", "#202124"));
        list.add(new ThemeModel("#1A1A1B", "#2D2D2E", "#FFFFFF"));
        list.add(new ThemeModel("#000000", "#1C1C1C", "#FFFFFF"));
        return list;
    }

    public static List<ThemeModel> getColoursThemes() {
        List<ThemeModel> list = new ArrayList<>();
        list.add(new ThemeModel("#1B2631", "#2E4053", "#FFFFFF"));
        list.add(new ThemeModel("#145A32", "#1D8348", "#FFFFFF"));
        list.add(new ThemeModel("#641E16", "#922B21", "#FFFFFF"));
        list.add(new ThemeModel("#4A235A", "#633974", "#FFFFFF"));
        list.add(new ThemeModel("#784212", "#AF601A", "#FFFFFF"));
        list.add(new ThemeModel("#0E6251", "#148F77", "#FFFFFF"));
        list.add(new ThemeModel("#1B4F72", "#2874A6", "#FFFFFF"));
        list.add(new ThemeModel("#512E5F", "#76448A", "#FFFFFF"));
        list.add(new ThemeModel("#17202A", "#2C3E50", "#FFFFFF"));
        return list;
    }

    public static List<ThemeModel> getDarkGradientThemes() {
        List<ThemeModel> list = new ArrayList<>();
        list.add(new ThemeModel("#2C3E50,#000000", "#34495E", "#FFFFFF"));
        list.add(new ThemeModel("#1F1C2C,#928DAB", "#3B3B58", "#FFFFFF"));
        list.add(new ThemeModel("#0F2027,#203A43,#2C5364", "#203A43", "#FFFFFF"));
        list.add(new ThemeModel("#232526,#414345", "#414345", "#FFFFFF"));
        list.add(new ThemeModel("#434343,#000000", "#000000", "#FFFFFF"));
        list.add(new ThemeModel("#16222A,#3A6073", "#3A6073", "#FFFFFF"));
        list.add(new ThemeModel("#114357,#F29492", "#F29492", "#FFFFFF"));
        return list;
    }

    public static List<ThemeModel> getLightGradientThemes() {
        List<ThemeModel> list = new ArrayList<>();
        list.add(new ThemeModel("#E0EAFC,#CFDEF3", "#CFDEF3", "#000000"));
        list.add(new ThemeModel("#FAD0C4,#FFD1FF", "#FFD1FF", "#000000"));
        list.add(new ThemeModel("#89F7FE,#66A6FF", "#66A6FF", "#000000"));
        list.add(new ThemeModel("#B3FFAB,#12FFF7", "#12FFF7", "#000000"));
        list.add(new ThemeModel("#FF9A9E,#FAD0C4", "#FAD0C4", "#000000"));
        list.add(new ThemeModel("#A1C4FD,#C2E9FB", "#C2E9FB", "#000000"));
        list.add(new ThemeModel("#D4FC79,#96E6A1", "#96E6A1", "#000000"));
        return list;
    }

    public static List<ThemeModel> getKawaiiThemes() {
        List<ThemeModel> list = new ArrayList<>();
        list.add(new ThemeModel("#D4ECFB,#C3E4FC", "#FFFDF8", "#2D3142")); // Kawaii Cloud 3D
        return list;
    }

    public static List<ThemeModel> getSuaveWhiteThemes() {
        List<ThemeModel> list = new ArrayList<>();
        list.add(new ThemeModel("#FFFFFF", "#171824", "#FFFFFF")); // Suave White
        return list;
    }

    public static List<ThemeModel> getAdditionalThemes() {
        List<ThemeModel> list = new ArrayList<>();
        list.add(new ThemeModel("#000000", "rgb", "#FFFFFF")); // RGB Theme
        list.add(new ThemeModel("#000000", "rgb", "#FFFFFF")); // RGB Theme
        list.add(new ThemeModel("#01269B,#0B8ED6", "#33FFFFFF", "#FFFFFF"));

        list.add(new ThemeModel("#130D55,#B950A2", "#33FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#7A4C28,#55290E", "#33FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#00C6FF,#0072FF", "#33FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#FE6B8B,#FF8E53", "#33FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#A8FF78,#78FFD6", "#33FFFFFF", "#000000"));
        list.add(new ThemeModel("#E6B0AA,#FADBD8", "#33FFFFFF", "#000000"));
        list.add(new ThemeModel("#005C97,#363795", "#33FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#11998E,#38EF7D", "#33FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#FF416C,#FF4B2B", "#33FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#5F2C82,#49A09D", "#33FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#757F9A,#D7DDE8", "#33FFFFFF", "#000000"));
        list.add(new ThemeModel("#F7971E,#FFD200", "#33FFFFFF", "#000000"));
        list.add(new ThemeModel("#FF00C3,#00FFE5", "#22000000", "#FFFFFF"));
        list.add(new ThemeModel("#1A2980,#26D0CE", "#22000000", "#FFFFFF"));
        list.add(new ThemeModel("#FFFFFF,#F1F1F1", "#1A000000", "#000000"));
        list.add(new ThemeModel("#0F2027,#203A43,#2C5364", "#20FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#DA22FF,#9733EE", "#22000000", "#FFFFFF"));
        list.add(new ThemeModel("#4A00E0,#8E2DE2", "#22000000", "#FFFFFF"));
        list.add(new ThemeModel("#F00000,#DC281E", "#20FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#00F260,#0575E6", "#22000000", "#FFFFFF"));
        list.add(new ThemeModel("#83A4D4,#B6FBFF", "#22000000", "#000000"));
        list.add(new ThemeModel("#7F00FF,#E100FF", "#22000000", "#FFFFFF"));
        list.add(new ThemeModel("#00C9FF,#92FE9D", "#22000000", "#000000"));
        list.add(new ThemeModel("#2C2C2C,#3A3A3A", "#22FFFFFF", "#FFFFFF"));
        list.add(new ThemeModel("#12FFF7,#B3FFAB", "#22000000", "#000000"));
        list.add(new ThemeModel("#ff9966,#ff5e62", "#22000000", "#FFFFFF"));
        return list;
    }
}

