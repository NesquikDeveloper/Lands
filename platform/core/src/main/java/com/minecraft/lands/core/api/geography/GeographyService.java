package com.minecraft.lands.core.api.geography;

import com.minecraft.lands.core.Constant;
import com.minecraft.lands.core.Lands;
import com.minecraft.lands.core.util.list.http.HttpRequest;
import com.google.gson.JsonObject;

import java.util.logging.Level;

public class GeographyService {

    public static GeographyBuilder getGeography(String address) {
        try {
            HttpRequest request = HttpRequest.get("http://ip-api.com/json/" + address)
                    .connectTimeout(5000)
                    .readTimeout(5000)
                    .userAgent(Constant.SERVER_NAME.toLowerCase() + "/1.0.0")
                    .accept(HttpRequest.CONTENT_TYPE_JSON);

            int code = request.code();

            if (code == 200 || request.ok()) {
                JsonObject data = Lands.PARSER.parse(request.reader()).getAsJsonObject();

                String status = data.get("status").getAsString();

                if (!status.equalsIgnoreCase("success")) return GeographyBuilder.builder().build();

                return GeographyBuilder.builder()
                        .address(address)
                        .country(data.get("country").getAsString())
                        .city(data.get("city").getAsString())
                        .region(data.get("regionName").getAsString())
                        .asn(data.get("as").getAsString())
                        .build();
            } else
                return GeographyBuilder.builder().build();

        } catch (Exception e) {
            Lands.getLogger().log(Level.WARNING, "Não foi possível requisitar os dados do IP: " + address, e);
        }

        return GeographyBuilder.builder().build();
    }
}
