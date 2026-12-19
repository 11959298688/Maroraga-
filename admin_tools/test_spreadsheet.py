import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
from zipfile import ZipFile

from openpyxl import load_workbook
from spreadsheet import export_xlsx, validate


class WorkbookTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.target = Path(self.temp.name) / 'estoque.xlsx'
        self.spec = {'columns': ['Produto', 'Quantidade', 'Código'],
                     'rows': [['Caixa', 8, '0001'], ['Fita', 4, '0002']], 'totals': [1]}

    def test_create_and_read_real_xlsx(self):
        export_xlsx(self.spec, self.target)
        with ZipFile(self.target) as z:
            self.assertIsNone(z.testzip())
        book = load_workbook(self.target)
        self.addCleanup(book.close)
        self.assertEqual(book.sheetnames, ['Dados', 'Resumo'])
        self.assertEqual(book['Dados']['C2'].value, '0001')
        self.assertEqual(book['Dados'].freeze_panes, 'A2')
        self.assertEqual(book['Dados'].auto_filter.ref, 'A1:C3')
        self.assertEqual(book['Resumo']['B2'].value, '=SUM(Dados!B2:B3)')
        cached = load_workbook(self.target, data_only=True)
        self.addCleanup(cached.close)
        self.assertEqual(cached['Resumo']['B2'].value, 12)

    def test_formula_and_url_injection_as_text(self):
        self.spec['rows'] = [['=2+2', 1, 'https://example.invalid/'], ['@SUM(A1)', 2, '+123']]
        export_xlsx(self.spec, self.target)
        book = load_workbook(self.target)
        self.addCleanup(book.close)
        sheet = book['Dados']
        self.assertEqual(sheet['A2'].data_type, 's')
        self.assertEqual(sheet['A2'].value, '=2+2')
        self.assertIsNone(sheet['C2'].hyperlink)
        self.assertEqual(sheet['C3'].value, '+123')

    def test_preserve_existing(self):
        self.target.write_bytes(b'original')
        with self.assertRaises(FileExistsError):
            export_xlsx(self.spec, self.target)
        self.assertEqual(self.target.read_bytes(), b'original')

    def test_reject_invalid_shape_before_write(self):
        self.spec['rows'] = [['only one cell']]
        with self.assertRaises(ValueError):
            export_xlsx(self.spec, self.target)
        self.assertFalse(self.target.exists())

    def test_reject_non_numeric_total_and_nan(self):
        for bad in ['12', True, float('nan'), float('inf'), 10**50]:
            with self.subTest(value=bad):
                self.spec['rows'][0][1] = bad
                with self.assertRaises(ValueError):
                    validate(self.spec)

    def test_reject_limits_and_paths(self):
        self.spec['rows'] *= 501
        with self.assertRaises(ValueError):
            validate(self.spec)
        with self.assertRaises(ValueError):
            export_xlsx({'columns':['Item'],'rows':[]}, self.target.with_suffix('.xlsm'))

    def test_remove_partial_on_write_failure(self):
        with patch('spreadsheet.xlsxwriter.Workbook', side_effect=RuntimeError('synthetic')):
            with self.assertRaises(RuntimeError):
                export_xlsx(self.spec, self.target)
        self.assertFalse(self.target.exists())

    def test_empty_summary(self):
        export_xlsx({'columns':['Quantidade'],'rows':[],'totals':[0]}, self.target)
        book = load_workbook(self.target, data_only=True)
        self.addCleanup(book.close)
        self.assertEqual(book['Resumo']['B2'].value, 0)


if __name__ == '__main__':
    unittest.main()
