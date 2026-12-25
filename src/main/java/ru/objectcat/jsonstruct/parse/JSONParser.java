package ru.objectcat.jsonstruct.parse;

import ru.objectcat.jsonstruct.JSONObject;
import ru.objectcat.jsonstruct.JSONArray;
import ru.objectcat.jsonstruct.JSONParserException;
import ru.objectcat.jsonstruct.entity.Entity;

public class JSONParser {
	
	private static final String INTEGER_PART_NUMBER_FORMAT = "\\A-?(?:0|[1-9]\\d*)";
	private static final String FRACTIONAL_PART_NUMBER_FORMAT = "(?:\\.\\d+)";
	private static final String EXPONENT_PART_NUMBER_FORMAT = "(?:[eE][+-]?\\d+)?";
	
	public static String parseString(Entity entity) throws JSONParserException {
		String result = "";
		while(isNext(entity)) {
			char el = entity.next();
			if(el == '"') {
				if(!isNext(entity)) {
					throw new JSONParserException("JSON is not complete");
				}
				entity.next();
				return result;
			}else if(el == '\\') {
				if(!isNext(entity)) {
					throw new JSONParserException("no escape sequences");
				}
				el = entity.next();
			}
			result += el;
		}
		throw new JSONParserException("no end sumbol '\"'");
	}
	
	public static Object parseOther(Entity entity) throws JSONParserException {
		char el = entity.getElement();
		String val = "";
		while(isNext(entity) && !(isIndent(el) || el == ',' || el == '}' || el == ']')) {
			val += el;
			el = entity.next();
		}
		if(val.equals("true")) {
			return true;
		}else if(val.equals("false")) {
			return false;
		}else if(val.equals("null")) {
			return null;
		}else if(val.matches(INTEGER_PART_NUMBER_FORMAT + "\\z")) {
			return Long.parseLong(val);
		}else if(val.matches(INTEGER_PART_NUMBER_FORMAT + FRACTIONAL_PART_NUMBER_FORMAT + "?" + EXPONENT_PART_NUMBER_FORMAT + "?\\z")) {
			return Double.parseDouble(val);
		}
		throw new JSONParserException("Does not match the format");
	}
	
	public static Object parseValue(Entity entity) throws JSONParserException {
		return switch(entity.getElement()) {
		case '"' -> parseString(entity);
		case '{' -> JSONObject.parse(entity);
		case '[' -> JSONArray.parse(entity);
		default -> parseOther(entity);
		};
	}
	
	private static boolean isNext(Entity entity) throws JSONParserException{
		try {
			return entity.isNext();
		}catch(Exception e) {
			throw new JSONParserException("An exception occurred on the read sied:", e);
		}
	}
	
	private static boolean isIndent(char element) {
		return element == ' ' || 
				element == '\t' || 
				element == '\n' ||
				element == '\r';
	}
	
}
