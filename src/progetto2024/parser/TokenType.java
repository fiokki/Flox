package progetto2024.parser;


public enum TokenType {
	// used internally by the tokenizer, should never been accessed by the parser
	SYMBOL, KEYWORD, SKIP, 
	// non singleton categories
	IDENT, NUM, STRING,
	// end-of-file
	EOF, 	
	// symbols
	ASSIGN, MINUS, PLUS, TIMES, DIVIDED, NOT, AND, OR, EQ, NEQ, GT, GEQ, LT, LEQ, STMT_SEP, PAIR_OP, OPEN_PAR, CLOSE_PAR, 
	OPEN_BLOCK, CLOSE_BLOCK, OPEN_DICT, CLOSE_DICT, DICT_SEP,
	// keywords
	PRINT, VAR, BOOL, IF, ELSE, FST, SND, FOR, OF,
}