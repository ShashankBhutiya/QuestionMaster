import json

def escape_sql_string(val):
    if val is None:
        return "NULL"
    return "'" + str(val).replace("'", "''") + "'"

def format_sql_array(arr):
    if arr is None:
        return "NULL"
    # Postgres array literal: ARRAY['a', 'b']
    elements = [escape_sql_string(x) for x in arr]
    return "ARRAY[" + ", ".join(elements) + "]"

def main():
    with open('questions_import.json', 'r', encoding='utf-8') as f:
        questions = json.load(f)

    sql_lines = []
    sql_lines.append("INSERT INTO public.questions (subject, exam_name, paper_date, type, question_text, options, correct_option, correct_answer, solution_text, question_image, explanation_image)")
    sql_lines.append("VALUES")

    values_list = []
    for q in questions:
        subject = escape_sql_string(q.get('subject'))
        exam = escape_sql_string(q.get('exam_name'))
        date = escape_sql_string(q.get('paper_date'))
        q_type = escape_sql_string(q.get('type'))
        text = escape_sql_string(q.get('question_text'))
        
        options = format_sql_array(q.get('options'))
        
        correct_opt = escape_sql_string(q.get('correct_option'))
        
        correct_ans = str(q.get('correct_answer')) if q.get('correct_answer') is not None else "NULL"
        
        # Ensure solution text is not empty string mapped to something weird, just empty string ' ' or NULL if preferred. 
        # The prompt had empty strings. Let's keep them as empty strings if present.
        sol_text = escape_sql_string(q.get('solution_text'))
        q_img = escape_sql_string(q.get('question_image'))
        expl_img = escape_sql_string(q.get('explanation_image'))

        row = f"({subject}, {exam}, {date}, {q_type}, {text}, {options}, {correct_opt}, {correct_ans}, {sol_text}, {q_img}, {expl_img})"
        values_list.append(row)

    sql_lines.append(",\n".join(values_list) + ";")

    with open('seed_questions.sql', 'w', encoding='utf-8') as f:
        f.write("\n".join(sql_lines))

    print(f"Generated SQL insert for {len(questions)} questions in seed_questions.sql")

if __name__ == "__main__":
    main()
