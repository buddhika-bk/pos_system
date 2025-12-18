package lk.webpoint.util;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import lk.webpoint.dto.shopDTO;

import java.io.IOException;

public class ShopDTODeserializer extends StdDeserializer<shopDTO> {

    public ShopDTODeserializer() {
        this(null);
    }

    public ShopDTODeserializer(Class<?> vc) {
        super(vc);
    }

    @Override
    public shopDTO deserialize(JsonParser jp, DeserializationContext ctxt) throws IOException {
        JsonNode node = jp.getCodec().readTree(jp);

        String id = node.has("_id") ? node.get("_id").asText() : null;
        String shopname = node.has("shopname") ? node.get("shopname").asText() : null;
        String owner = node.has("owner") ? node.get("owner").asText() : null;
        String address = node.has("address") ? node.get("address").asText() : null;

        // Handle both phone1 and phonenumber fields
        String phone1 = null;
        if (node.has("phone1")) {
            phone1 = node.get("phone1").asText();
        } else if (node.has("phonenumber")) {
            phone1 = node.get("phonenumber").asText();
        }

        String phone2 = node.has("phone2") ? node.get("phone2").asText() : null;
        String opentime = node.has("opentime") ? node.get("opentime").asText() : null;
        String closetime = node.has("closetime") ? node.get("closetime").asText() : null;
        String verifycode = node.has("verifycode") ? node.get("verifycode").asText() : null;

        return new shopDTO(id, shopname, owner, address, phone1, phone2, opentime, closetime, verifycode);
    }
}