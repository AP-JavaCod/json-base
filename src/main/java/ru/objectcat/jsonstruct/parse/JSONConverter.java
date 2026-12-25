package ru.objectcat.jsonstruct.parse;

import ru.objectcat.jsonstruct.JSONParserException;
import ru.objectcat.jsonstruct.entity.Entity;

public abstract class JSONConverter <T extends Iterable<R>, R> {
	
	private final char START;
	private final char END;
	
	protected JSONConverter(char start, char end) {
		START = start;
		END = end;
	}
	
	public String format(T value) {
		String result = "";
		for(R el : value) {
			if(!result.equals("")) {
				result += ',';
			}
			result += formatValue(el);
		}
		return START + result + END;
	}
	
	public T parse(Entity entity) throws JSONParserException {
		T json = createJSON();
		if(!(positionElement(entity) && entity.getElement() == START)) {
			throw new JSONParserException("no initial sumbol '" + START + "'");
		}
		while(isNext(entity)) {
			entity.next();
			if(!positionElement(entity)) {
				throw new JSONParserException("no end sumbol '" + END + "'");
			}else if(entity.getElement() == END) {
				if(isNext(entity)) {
					entity.next();
				}
				return json;
			}
			parseValue(json, entity);
			if(!(positionElement(entity) && (entity.getElement() == ',' || entity.getElement() == END))) {
				throw new JSONParserException("no sumbol ',' or '" + END + "'");
			}else if(entity.getElement() == END) {
				if(isNext(entity)) {
					entity.next();
				}
				return json;
			}
		}
		throw new JSONParserException("no end sumbol '" + END + "'");
	}
	
	protected abstract String  formatValue(R element);
	protected abstract T createJSON();
	protected abstract void parseValue(T json, Entity entity) throws JSONParserException;
	
	protected boolean positionElement(Entity entity) throws JSONParserException {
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
	
	private boolean isIndent(char element) {
		return element == ' ' ||
				element == '\t' ||
				element == '\n' ||
				element == '\r';
	}
	
	protected boolean isNext(Entity entity) throws JSONParserException {
		try {
			return entity.isNext();
		}catch (Exception e) {
			throw new JSONParserException("An exception occurred on the read sied:", e);
		}
	}

}
