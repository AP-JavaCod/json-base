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
	
	public static JSONObject parseObject(Entity entity) throws JSONParserException{
		JSONObject json = new JSONObject();
		if(parseJSON(entity, '{', '}', e -> json.add(parseKeyValue(e)))) {
			return json;
		}
		throw new JSONParserException("no end sumbol '}'");
	}
	
	public static JSONArray parseArray(Entity entity) throws JSONParserException {
		JSONArray json = new JSONArray();
		if(parseJSON(entity, '[', ']', e -> json.add(parseValue(e)))) {
			return json;
		}
		throw new JSONParserException("no end sumbol ']'");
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
		case '{' -> parseObject(entity);
		case '[' -> parseArray(entity);
		default -> parseOther(entity);
		};
	}
	
	private static boolean parseJSON(Entity entity, char start, char end, JSONParse parse) throws JSONParserException {
		if(!positionStart(entity, start)) {
			throw new JSONParserException("no initial sumbol '" + start + "'");
		}
		while(isNext(entity)) {
			entity.next();
			if(!positionElement(entity)) {
				throw new JSONParserException("no end sumbol '" + end + "'");
			}else if(entity.getElement() == end) {
				if(isNext(entity)) {
					entity.next();
				}
				return true;
			}
			parse.parse(entity);
			if(!positionEnd(entity, end)) {
				throw new JSONParserException("no sumbol ',' or '" + end + "'");
			}else if(entity.getElement() == end) {
				if(isNext(entity)) {
					entity.next();
				}
				return true;
			}
		}
		return false;
	}
	
	private static JSONObject.KeyValue parseKeyValue(Entity entity) throws JSONParserException{
		String key = parseString(entity);
		if(!positionElement(entity) || entity.getElement() != ':') {
			throw new JSONParserException("There is on key and value separator");
		}
		if(!isNext(entity)) {
			throw new JSONParserException("no value");
		}
		entity.next();
		positionElement(entity);
		Object value = parseValue(entity);
		return new JSONObject.KeyValue(key, value);
	}
	
	private static boolean positionElement(Entity entity) throws JSONParserException {
		if(entity.isElement() && !isIndent(entity.getElement())) {
			return true;
		}
		while(isNext(entity)) {
			char el = entity.next();
			if(!isIndent(el)) {
				return true;
			}
		}
		return false;
	}
	
	private static boolean positionStart(Entity entity, char start) throws JSONParserException {
		return positionElement(entity) && entity.getElement() == start;
	}
	
	private static boolean positionEnd(Entity entity, char end) throws JSONParserException {
		return positionElement(entity) && (entity.getElement() == ',' || entity.getElement() == end);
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
	
	@FunctionalInterface
	private interface JSONParse{
		
		void parse(Entity entity) throws JSONParserException;
		
	}
	
}
