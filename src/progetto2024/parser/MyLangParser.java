package progetto2024.parser;

import java.io.IOException;
import java.text.ParseException;

import progetto2024.parser.ast.*;

import static java.util.Objects.requireNonNull;
import static progetto2024.parser.TokenType.*;


/*
Prog ::= StmtSeq EOF
StmtSeq ::= Stmt (';' StmtSeq)?
Stmt ::= 'var'? IDENT '=' Exp | 'print' Exp |  'if' '(' Exp ')' Block ('else' Block)? | 'for' '(' 'var' IDENT 'of Exp ')' Block 
Block ::= '{' StmtSeq '}'
Exp ::= Logical (',' Logical)* 
Logical ::= Comp (('&&' | '||') Comp)* 
Comp ::= Add (('==' | '!=' | '>' | '<' | '<=' | '>=') Add)*
Add ::= Mul ('+' Mul)*
Mul::= Unary (('*' | '/') Unary)*
Unary ::= 'fst' Unary | 'snd' Unary | '-' Unary | '!' Unary | Dict 
Dict ::= Atom ('[' Exp (':' Exp?)? ']')* 
Atom :: = '[' Exp ':' Exp ']' | BOOL | NUM | IDENT | STRING | '(' Exp ')'
*/

public class MyLangParser implements Parser {

	private final MyLangTokenizer tokenizer; // the tokenizer used by the parser

	/*
	 * reads the next token through the  tokenizer associated with the
	 * parser; TokenizerExceptions are chained into corresponding ParserExceptions
	 */
	private void nextToken() throws ParserException {
		try {
			tokenizer.next();
		} catch (TokenizerException e) {
			throw new ParserException(e);
		}
	}

	// decorates error message with the corresponding line number
	private String lineErrMsg(String msg) {
		return String.format("on line %s: %s", tokenizer.getLineNumber(), msg);
	}

	/*
	 * checks whether the token type of the currently recognized token matches
	 * 'expected'; if not, it throws a corresponding ParserException
	 */
	private void match(TokenType expected) throws ParserException {
		final var found = tokenizer.tokenType();
		if (found != expected)
			throw new ParserException(
					lineErrMsg(String.format("Expecting %s, found %s('%s')", expected, found, tokenizer.tokenString())));
	}

	/*
	 * checks whether the token type of the currently recognized token matches
	 * 'expected'; if so, it reads the next token, otherwise it throws a
	 * corresponding ParserException
	 */
	private void consume(TokenType expected) throws ParserException {
		match(expected);
		nextToken();
	}

	// throws a ParserException because the current token was not expected
	private <T> T unexpectedTokenError() throws ParserException {
		throw new ParserException(lineErrMsg(
				String.format("Unexpected token %s ('%s')", tokenizer.tokenType(), tokenizer.tokenString())));
	}

	// associates the parser with a corresponding non-null  tokenizer
	public MyLangParser(MyLangTokenizer tokenizer) {
		this.tokenizer = requireNonNull(tokenizer);
	}

	/*
	 * parses a program Prog ::= StmtSeq EOF
	 */
	@Override
	public Prog parseProg() throws ParserException {
		nextToken(); // one look-ahead symbol
		final var prog = new MyLangProg(parseStmtSeq());
		match(EOF); // last token must have type EOF
		return prog;
	}

	@Override
	public void close() throws IOException {
		if (tokenizer != null)
			tokenizer.close();
	}

	/*
	 * parses a non empty sequence of statements, binary operator STMT_SEP is right
	 * associative StmtSeq ::= Stmt (';' StmtSeq)?
	 */
	private StmtSeq parseStmtSeq() throws ParserException {
		final var stmt = parseStmt();
		StmtSeq stmtSeq;
		if (tokenizer.tokenType() == STMT_SEP) {
			nextToken();
			stmtSeq = parseStmtSeq();
		} else {
			stmtSeq = new EmptyStmtSeq();
		}
		return new NonEmptyStmtSeq(stmt, stmtSeq);
	}

	/*
	 * parses a statement Stmt ::= 'var'? IDENT '=' Exp | 'print' Exp | 'if' '(' Exp
	 * ')' Block ('else' Block)?
	 */
	private Stmt parseStmt() throws ParserException {
		return switch (tokenizer.tokenType()) {
		case PRINT -> parsePrintStmt();
		case VAR -> parseVarStmt();
		case IDENT -> parseAssignStmt();
		case IF -> parseIfStmt();
		case FOR -> parseForStmt(); 
		default -> unexpectedTokenError();
		};
	}

	/*
	 * parses the 'print' statement Stmt ::= 'print' Exp
	 */
	private PrintStmt parsePrintStmt() throws ParserException {
		consume(PRINT); // or nextToken() since PRINT has already been recognized
		return new PrintStmt(parseExp());
	}

	/*
	 * parses the 'var' statement Stmt ::= 'var' IDENT '=' Exp
	 */
	private VarStmt parseVarStmt() throws ParserException {
		consume(VAR); // or nextToken() since VAR has already been recognized
		final var var = parseVariable();
		consume(ASSIGN);
		return new VarStmt(var, parseExp());
	}

	/*
	 * parses the assignment statement Stmt ::= IDENT '=' Exp
	 */
	private AssignStmt parseAssignStmt() throws ParserException {
		final var var = parseVariable();
		consume(ASSIGN);
		return new AssignStmt(var, parseExp());
	}

	/*
	 * parses the 'if' statement Stmt ::= 'if' '(' Exp ')' Block ('else' Block)?
	 */
	private IfStmt parseIfStmt() throws ParserException {
		consume(IF); // or nextToken() since IF has already been recognized
		final var exp = parseRoundPar();
		final var thenBlock = parseBlock();
		if (tokenizer.tokenType() != ELSE)
			return new IfStmt(exp, thenBlock);
		nextToken();
		return new IfStmt(exp, thenBlock, parseBlock());
	}

	// parses the 'for' statement For ::= 'for' '(' 'var' IDENT 'of' Exp ')' Block
	private ForStmt parseForStmt() throws ParserException{
		consume(FOR);
		consume(OPEN_PAR);
		consume(VAR);
		final Variable var = parseVariable();
		consume(OF);
		final Exp exp = parseExp();
		consume(CLOSE_PAR);
		final Block block = parseBlock();
		return new ForStmt(var, exp, block);
	}

	/*
	 * parses a block of statements Block ::= '{' StmtSeq '}'
	 */
	private Block parseBlock() throws ParserException {
		consume(OPEN_BLOCK);
		final var stmts = parseStmtSeq();
		consume(CLOSE_BLOCK);
		return new Block(stmts);
	}

	/*
	 * parses expressions, starting from the lowest precedence operator PAIR_OP
	 * which is left-associative Exp ::= Logical (',' Logical)*
	 */

	private Exp parseExp() throws ParserException {
		var exp = parseLogical();
		while (tokenizer.tokenType() == PAIR_OP) {
			nextToken();
			exp = new PairLit(exp, parseLogical());
		}
		return exp;
	}

	/*
	 * parses expressions, starting from the lowest precedence operators AND or OR which are
	 * left-associative Logical ::= Comp (('&&' | '||') Comp)*
	 */
	private Exp parseLogical() throws ParserException {
		var exp = parseComp();
		var op = tokenizer.tokenType();
		while (op == AND || op == OR) {
			nextToken();
			exp = switch (op) {
			case AND -> new And(exp, parseComp());
			case OR -> new Or(exp, parseComp());
			default -> unexpectedTokenError(); // unreachable, kept to make the switch exhaustive
			};
			op = tokenizer.tokenType();
		}
		return exp;
	}

	/*
	 * parses expressions, starting from the lowest precedence operators EQ | NEQ | GT | LT | GEQ | LEQ which are
	 * left-associative Comp ::= Add (('==' | '!=' | '>' | '<' | '<=' | '>=') Add)*
	 */
	private Exp parseComp() throws ParserException {
		var exp = parseAdd();
		var op = tokenizer.tokenType();
		while (op == EQ || op == NEQ || op == LT || op == GT || op == LEQ || op == GEQ) {
			nextToken();
			exp = switch (op) {
			case EQ -> new Eq(exp, parseAdd());
			case NEQ -> new Neq(exp, parseAdd());
			case LT -> new Lt(exp, parseAdd());
			case GT -> new Gt(exp, parseAdd());
			case LEQ -> new Leq(exp, parseAdd());
			case GEQ -> new Geq(exp, parseAdd());
			default -> unexpectedTokenError(); // unreachable, kept to make the switch exhaustive
			};
			op = tokenizer.tokenType();
		}
		return exp;
	}

	/*
	 * parses expressions, starting from the lowest precedence operator PLUS which
	 * is left-associative Add ::= Mul ('+' Mul)*
	 */
	private Exp parseAdd() throws ParserException {
		var exp = parseMul();
		while (tokenizer.tokenType() == PLUS) {
			nextToken();
			exp = new Add(exp, parseMul());
		}
		return exp;
	}

	/*
	 * parses expressions, starting from the lowest precedence operators TIMES or DIVISON which
	 * are left-associative Mul::= Unary (('*' | '/') Unary)*
	 */
	private Exp parseMul() throws ParserException {
		var exp = parseUnary();
		TokenType op = tokenizer.tokenType();
		while (op == TIMES || op == DIVIDED) {
			nextToken();
			if(op == TIMES){ 
				exp = new Mul(exp, parseUnary());
			}
			else{
				exp = new Div(exp, parseUnary());
			}
			op = tokenizer.tokenType();
		}
		return exp;
	}

	private Exp parseUnary() throws ParserException{
		return switch (tokenizer.tokenType()) {
			case FST -> parseFst();
			case SND -> parseSnd();
			case NOT -> parseNot();
			case MINUS -> parseMinus();
			default ->  parseDict();
		};
	}

	//Dict ::= Atom ('[' Exp (':' Exp?)? ']')* 
	private Exp parseDict() throws ParserException{
		var exp1 = parseAtom();
		while(tokenizer.tokenType() == OPEN_DICT){
			nextToken();
			if(tokenizer.tokenType() == DICT_SEP){
				nextToken();
				var exp2 = parseExp();
				exp1 = new DictSearch(exp1, exp2);
			}
			else{
				var exp2 = parseExp();
				if(tokenizer.tokenType() == DICT_SEP){
					nextToken();
					if(tokenizer.tokenType() == CLOSE_DICT){
						exp1 = new DictDelete(exp1, exp2);
					} else {
						var exp3 = parseExp();
						exp1 = new DictUpdate(exp1, exp2, exp3);
					}
				} else {
					exp1 = new DictGet(exp1, exp2);
				}
			}
			consume(CLOSE_DICT);
		}
		return exp1;
	}

	/*
	 * parses expressions of type Atom Atom ::= '[' Exp ':' Exp ']' | BOOL | NUM | IDENT | '(' Exp ')'
	 */
	private Exp parseAtom() throws ParserException {
		return switch (tokenizer.tokenType()) {
		case NUM -> parseNum();
		case IDENT -> parseVariable();
		case OPEN_PAR -> parseRoundPar();
		case BOOL -> parseBoolean();
		case OPEN_DICT -> parseDictLit();
		case STRING -> parseString();
		default -> unexpectedTokenError();
		};
	}

	// parses number literals
	private IntLiteral parseNum() throws ParserException {
		final var val = tokenizer.intValue();
		nextToken(); // if tokenizer.intValue() does not throw an exception, then NUM has been recognized
		return new IntLiteral(val);
	}

	// parses boolean literals
	private BoolLiteral parseBoolean() throws ParserException {
		final var val = tokenizer.boolValue();
		nextToken(); // if tokenizer.boolValue() does not throw an exception, then BOOL has been recognized
		return new BoolLiteral(val);
	}

	// parses strings
	private StringLiteral parseString() throws ParserException{
		final var val = tokenizer.stringValue();
		nextToken();
		return new StringLiteral(val);	
	}

	// parses variable identifiers
	private Variable parseVariable() throws ParserException {
		final var name = tokenizer.tokenString();
		consume(IDENT); // this check is necessary for parsing correctly the 'var' statement
		return new Variable(name);
	}

	/*
	 * parses expressions with unary operator MINUS Atom ::= '-' Atom
	 */
	private Sign parseMinus() throws ParserException {
		consume(MINUS); // or nextToken() since MINUS has already been recognized
		return new Sign(parseUnary());
	}

	/*
	 * parses expressions with unary operator FST Atom ::= 'fst' Atom
	 */
	private Fst parseFst() throws ParserException {
		consume(FST); // or nextToken() since FST has already been recognized
		return new Fst(parseUnary());	
	}

	/*
	 * parses expressions with unary operator SND Atom ::= 'snd' Atom
	 */
	private Snd parseSnd() throws ParserException {
		consume(SND); // or nextToken() since SND has already been recognized
		return new Snd(parseUnary());
	}

	/*
	 * parses expressions with unary operator NOT Atom ::= '!' Atom
	 */
	private Not parseNot() throws ParserException {
		consume(NOT); // or nextToken() since NOT has already been recognized
		return new Not(parseUnary());
	}

	/*
	 * parses expressions delimited by parentheses Atom ::= '(' Exp ')'
	 */

	private Exp parseRoundPar() throws ParserException {
		consume(OPEN_PAR); // this check is necessary for parsing correctly the 'if' statement
		final var exp = parseExp();
		consume(CLOSE_PAR);
		return exp;
	}

	private DictLit parseDictLit() throws ParserException {
		consume(OPEN_DICT);
		Exp key = parseExp();
		consume(DICT_SEP);
		Exp value = parseExp();
		consume(CLOSE_DICT);
		return new DictLit(key, value);
	}
 
}