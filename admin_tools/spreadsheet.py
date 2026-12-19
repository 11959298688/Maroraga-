"""Optional, offline XLSX export; no network or account credentials."""
from __future__ import annotations

import json
import math
import sys
from pathlib import Path

import xlsxwriter

MAX_ROWS = 1000
MAX_COLUMNS = 32
MAX_STRING = 2048
MAX_JSON_BYTES = 4 * 1024 * 1024


def validate(spec: dict) -> tuple[list[str], list[list], list[int]]:
    if not isinstance(spec, dict) or set(spec) - {'columns', 'rows', 'totals'}:
        raise ValueError('Use columns, rows e totals (opcional).')
    columns, rows, totals = spec.get('columns'), spec.get('rows'), spec.get('totals', [])
    if not isinstance(columns, list) or not 1 <= len(columns) <= MAX_COLUMNS:
        raise ValueError('Quantidade de colunas inválida.')
    if any(not isinstance(c, str) or not c.strip() or len(c) > 100 for c in columns):
        raise ValueError('Cabeçalho inválido.')
    if len(set(c.casefold().strip() for c in columns)) != len(columns):
        raise ValueError('Cabeçalhos duplicados.')
    if not isinstance(rows, list) or len(rows) > MAX_ROWS:
        raise ValueError('Quantidade de linhas inválida.')
    for row in rows:
        if not isinstance(row, list) or len(row) != len(columns):
            raise ValueError('Linha com quantidade de células inválida.')
        for value in row:
            if value is None or isinstance(value, bool):
                continue
            if isinstance(value, str) and len(value) <= MAX_STRING:
                continue
            if type(value) in (int, float) and abs(value) <= 1e15 and math.isfinite(value):
                continue
            raise ValueError('Valor inválido; use texto, número limitado, booleano ou null.')
    if not isinstance(totals, list) or any(type(c) is not int or not 0 <= c < len(columns) for c in totals):
        raise ValueError('Totais devem usar índices de colunas válidos, começando em zero.')
    if len(set(totals)) != len(totals):
        raise ValueError('Colunas de total duplicadas.')
    for col in totals:
        if any(row[col] is not None and type(row[col]) not in (int, float) for row in rows):
            raise ValueError('Coluna de total deve conter apenas números ou células vazias.')
    return columns, rows, totals


def export_xlsx(spec: dict, output: Path) -> None:
    """Create a new workbook only; user-supplied strings never become formulas or links."""
    columns, rows, totals = validate(spec)
    output = Path(output)
    if output.suffix.lower() != '.xlsx':
        raise ValueError('O destino precisa terminar em .xlsx.')
    # Exclusive create: never replace an existing file, even on concurrent calls.
    with output.open('xb') as stream:
        try:
            with xlsxwriter.Workbook(stream, {'strings_to_formulas': False,
                                               'strings_to_urls': False,
                                               'strings_to_numbers': False}) as book:
                sheet = book.add_worksheet('Dados')
                header = book.add_format({'bold': True, 'bg_color': '#24364B', 'font_color': '#FFFFFF'})
                total_fmt = book.add_format({'bold': True, 'top': 1, 'num_format': '0.00'})
                sheet.freeze_panes(1, 0)
                for c, name in enumerate(columns):
                    sheet.write_string(0, c, name, header)
                    width = max([len(name)]+[len(str(row[c])) for row in rows if row[c] is not None])
                    sheet.set_column(c, c, min(42, max(12, width + 2)))
                for r, row in enumerate(rows, 1):
                    for c, value in enumerate(row):
                        if isinstance(value, str):
                            sheet.write_string(r, c, value)
                        elif value is not None:
                            sheet.write(r, c, value)
                if rows:
                    sheet.autofilter(0, 0, len(rows), len(columns)-1)
                if totals:
                    summary = book.add_worksheet('Resumo')
                    summary.write_row(0, 0, ['Coluna', 'Total'], header)
                    summary.set_column(0, 0, 32)
                    summary.set_column(1, 1, 18)
                    for r, c in enumerate(totals, 1):
                        summary.write_string(r, 0, columns[c])
                        number = math.fsum(row[c] for row in rows if row[c] is not None)
                        if rows:
                            col = xlsxwriter.utility.xl_col_to_name(c)
                            formula = f'=SUM(Dados!{col}2:{col}{len(rows)+1})'
                            summary.write_formula(r, 1, formula, total_fmt, number)
                        else:
                            summary.write_number(r, 1, 0, total_fmt)
        except BaseException:
            # Close before cleanup (including Windows).
            stream.close()
            output.unlink(missing_ok=True)
            raise


def main(argv: list[str]) -> int:
    if len(argv) != 3:
        print('Uso: python spreadsheet.py especificacao.json saida.xlsx', file=sys.stderr)
        return 2
    try:
        with Path(argv[1]).open('rb') as stream:
            raw = stream.read(MAX_JSON_BYTES + 1)
        if len(raw) > MAX_JSON_BYTES:
            raise ValueError('JSON muito grande.')
        export_xlsx(json.loads(raw), Path(argv[2]))
    except (OSError, ValueError, xlsxwriter.exceptions.XlsxWriterException):
        # Do not print paths, cell values or any secret-bearing exception details.
        print('Exportação recusada: revise a especificação, o caminho e se o arquivo já existe.', file=sys.stderr)
        return 1
    print('Arquivo XLSX criado.')
    return 0


if __name__ == '__main__':
    raise SystemExit(main(sys.argv))
