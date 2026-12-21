"""Sanity checks for the portfolio, using fictional documents and no network."""
from types import SimpleNamespace as Record

import pytest

from ai_agents.evaluation_agent.final.selection import build_choices, pieces
from ai_agents.evaluation_agent.final.validation import EvaluationError


def choices(quote):
    key = ("guide", "1", "delivery")
    proof = Record(key=lambda: key, quote=quote)
    item = Record(id="delivery", rule_evidence=[proof, proof])
    request = Record(approved_criteria=Record(items=[item]), work_record=Record(work_id="draft"))
    return build_choices(
        request,
        {"draft": "제안서 초안\n  납품 기한은 7일입니다. "},
        {"draft": "proposal"},
        {key: Record(content="검토 항목\n납품 기한을 명시한다.")},
        evidence=Record(policy_check=None),
    )


def test_selected_text_can_be_recovered_from_original():
    text = "제안서 초안\n  납품 기한은 7일입니다. "
    result = choices("납품 기한을 명시한다.")
    assert result.approved_rule_ids["delivery"] == ["r0002"]
    chosen = result.work[1]
    assert text[chosen["start"]:chosen["end"]] == chosen["text"] == "납품 기한은 7일입니다."


def test_unknown_evidence_is_rejected():
    with pytest.raises(EvaluationError):
        choices("존재하지 않는 의무 조항")


def test_unicode_offsets_across_blank_lines_and_segments():
    text = "  첫 줄\r\n\r\n" + "가" * 501 + "  "
    spans = list(pieces(text))
    assert len(spans) == 3
    assert all(text[start:end] == quote for quote, start, end in spans)
