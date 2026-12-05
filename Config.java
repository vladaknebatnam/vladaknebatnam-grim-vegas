package com.example.grimvegas;

import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

/** Файл config/grimvegas.json. Создаётся при первом запуске. */
public class Config {
    /** Рост долга за игровые сутки (24000 тиков), в процентах. */
    public int interestPercentPerDay = 50;
    /** Коллекторы бьют стёкла, выносят двери и копают яму. false = только приходят сами. */
    public boolean collectorsBreakBlocks = true;
    /** Шанс подхватить ЗППП после вызова, в процентах. */
    public int stiChancePercent = 30;
    /** Автоматически построить казино, офис займов и подворотню рядом со спавном. */
    public boolean buildCity = true;

    private static Config inst = new Config();

    public static Config get() {
        return inst;
    }

    public static void load() {
        Path p = FabricLoader.getInstance().getConfigDir().resolve("grimvegas.json");
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.exists(p)) {
                Config c = gson.fromJson(Files.readString(p), Config.class);
                if (c != null) inst = c;
            }
            Files.writeString(p, gson.toJson(inst));
        } catch (Exception e) {
            GrimVegas.LOG.warn("Не удалось прочитать конфиг, беру значения по умолчанию", e);
        }
    }
}
