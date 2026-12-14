import unittest
from datetime import datetime

from import_ranking_matrix import parse_matrix


class RankingMatrixTest(unittest.TestCase):
    def test_preserves_zero_and_skips_empty_duplicate_row(self):
        events, scores, skipped = parse_matrix([
            [2023, None, datetime(2023, 1, 22), "2023-03-12"],
            ["Player", "TOTAL", "Genesis 9", "Collision"],
            ["Mango", 5.0, 5.0, "0"],
            ["Mango", "0"],
        ])
        self.assertEqual(list(scores[0][1].values()), [5, 0])
        self.assertEqual(skipped, ["Mango"])
        self.assertEqual(events[0].date.isoformat(), "2023-01-22")

    def test_rejects_bad_totals_and_full_duplicate_rows(self):
        header = [[2023, None, "2023-01-22"], ["Player", "TOTAL", "Genesis 9"]]
        with self.assertRaisesRegex(ValueError, "TOTAL"):
            parse_matrix([*header, ["Mango", 10, 5]])
        with self.assertRaisesRegex(ValueError, "Duplicate player"):
            parse_matrix([*header, ["Mango", 5, 5], ["mango", 6, 6]])

    def test_rejects_fractional_points(self):
        with self.assertRaisesRegex(ValueError, "Expected whole points"):
            parse_matrix([[2023, None, "2023-01-22"], ["Player", "TOTAL", "Genesis 9"], ["Mango", None, 5.5]])

    def test_rejects_dates_without_a_year(self):
        with self.assertRaisesRegex(ValueError, "Invalid date"):
            parse_matrix([[2023, None, "22 jan"], ["Player", "TOTAL", "Genesis 9"], ["Mango", 5, 5]])


if __name__ == "__main__":
    unittest.main()
