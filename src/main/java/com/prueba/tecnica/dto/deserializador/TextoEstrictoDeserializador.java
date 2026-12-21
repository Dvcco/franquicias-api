package com.prueba.tecnica.dto.deserializador;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdScalarDeserializer;

import java.io.IOException;

public class TextoEstrictoDeserializador extends StdScalarDeserializer<String> {

    public TextoEstrictoDeserializador() {
        super(String.class);
    }

    @Override
    public String deserialize(JsonParser parser, DeserializationContext contexto) throws IOException {
        if (parser.currentToken() != JsonToken.VALUE_STRING) {
            return (String) contexto.handleUnexpectedToken(String.class, parser);
        }
        return parser.getText();
    }
}
