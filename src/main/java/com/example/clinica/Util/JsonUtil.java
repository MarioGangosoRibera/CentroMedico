package com.example.clinica.Util;

import com.example.clinica.Model.Especialidad;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;

public class JsonUtil {
    public static List<Especialidad> cargarEspecialidades() {
        try {
            InputStream input = JsonUtil.class.getResourceAsStream("/json/especialidades.json");
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(input, new TypeReference<List<Especialidad>>() {});
        } catch (Exception e) {
            e.printStackTrace();
            return java.util.Collections.emptyList();
        }
    }
}
