package ru.objectcat.jsonstruct;

import java.util.ArrayList;
import java.util.Collection;
import ru.objectcat.jsonstruct.entity.Entity;
import ru.objectcat.jsonstruct.entity.StringEntity;
import ru.objectcat.jsonstruct.parse.JSONConverter;
import ru.objectcat.jsonstruct.parse.JSONFormat;
import ru.objectcat.jsonstruct.parse.JSONParser;

public class JSONArray extends ArrayList<Object> {
	
	private static final JSONConverter<JSONArray, Object> FORMAT = new ArrayJSONFormat();

	public static JSONArray instalArray(Object... elements) {
		JSONArray array = new JSONArray();
		for(Object el : elements) {
			array.add(el);
		}
		return array;
	}
	
	@Deprecated
	public static JSONArray prse(String text) throws JSONParserException{
		return parse(new StringEntity(text));
	}
	
	public static JSONArray parse(Entity entit) throws JSONParserException {
		return FORMAT.parse(entit);
	}
	
	@Override
	public Object set(int index, Object element) {
		if(!JSONFormat.isValide(element)) {
			throw new IllegalArgumentException(element.getClass() +" is not a JSON type");
		}
		return super.set(index, element);
	}
	
	@Override
	public boolean add(Object element) {
		if(!JSONFormat.isValide(element)) {
			throw new IllegalArgumentException(element.getClass() + " is not a JSON type");
		}
		return super.add(element);
	}
	
	@Override
	public void add(int index, Object element) {
		if(!JSONFormat.isValide(element)) {
			throw new IllegalArgumentException(element.getClass() + " is not a JSON type");
		}
		super.add(index, element);
	}
	
	@Override
	public boolean addAll(Collection<? extends Object> collection) {
		collection.forEach(v -> add(v));
		return true;
	}
	
	@Override
	public boolean addAll(int index, Collection<? extends Object> collection) {
		int i = index;
		for(Object el : collection) {
			add(i, el);
			i++;
		}
		return true;
	}
	
	@Override
	public String toString() {
		return FORMAT.format(this);
	}
	
	private static class ArrayJSONFormat extends  JSONConverter<JSONArray, Object> {
		
		public ArrayJSONFormat() {
			super('[', ']');
		}
		
		@Override
		protected String formatValue(Object element) {
			return JSONFormat.formatJSONValue(element);
		}
		
		@Override
		protected JSONArray createJSON() {
			return new JSONArray();
		}
		
		@Override
		protected void parseValue(JSONArray json, Entity entity) throws JSONParserException {
			json.add(JSONParser.parseValue(entity));
		}
		
	}
	
}
