/*
 * Грамматика учебного конфигурационного языка (вариант 10).
 *
 * Значения: числа и массивы.
 * Объявление константы:  имя := значение
 * Вычисление константы:  ^[имя]
 */
grammar Config;

config
    : item* EOF
    ;

item
    : declaration
    | value
    ;

declaration
    : NAME ASSIGN value
    ;

value
    : NUMBER                                  # numberValue
    | LBRACE (value (COMMA value)*)? RBRACE   # arrayValue
    | CONST_OPEN NAME RBRACK                  # constantRef
    ;

ASSIGN     : ':=' ;
CONST_OPEN : '^[' ;
RBRACK     : ']' ;
LBRACE     : '{' ;
RBRACE     : '}' ;
COMMA      : ',' ;

NUMBER
    : '-'? ( DIGIT+ ('.' DIGIT*)? | '.' DIGIT+ ) EXPONENT?
    ;

NAME
    : LETTER+
    ;

WS
    : [ \t\r\n]+ -> skip
    ;

fragment DIGIT    : [0-9] ;
fragment LETTER   : [a-zA-Z] ;
fragment EXPONENT : [eE] [+-]? DIGIT+ ;
