import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { ArrowLeft, Plus, BookOpen, Search } from 'lucide-react'
import { apiRequest } from '../../services/api'
import './QuestionBank.css'

const emptyForm = {
  questionText: '',
  difficulty: 'MEDIUM',
  marks: 2,
  options: [
    { optionText: '', correct: true },
    { optionText: '', correct: false },
    { optionText: '', correct: false },
    { optionText: '', correct: false },
  ],
}

export default function QuestionBank() {
  const navigate = useNavigate()
  const [questions, setQuestions] = useState([])
  const [form, setForm] = useState(emptyForm)
  const [showForm, setShowForm] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [search, setSearch] = useState('')
  const [difficultyFilter, setDifficultyFilter] = useState('ALL')

  async function loadQuestions() {
    try {
      const data = await apiRequest('/questions')
      setQuestions(Array.isArray(data) ? data : [])
    } catch (err) {
      setError(err.message)
    }
  }

  useEffect(() => {
    loadQuestions()
  }, [])

  const filteredQuestions = useMemo(() => {
    const term = search.trim().toLowerCase()
    return questions.filter((question) => {
      const matchesDifficulty =
        difficultyFilter === 'ALL' ||
        question.difficulty === difficultyFilter
      const matchesSearch =
        !term ||
        String(question.questionText || '').toLowerCase().includes(term) ||
        String(question.id).includes(term)
      return matchesDifficulty && matchesSearch
    })
  }, [questions, search, difficultyFilter])

  function updateOption(index, value) {
    setForm((previous) => ({
      ...previous,
      options: previous.options.map((option, i) =>
        i === index ? { ...option, optionText: value } : option
      ),
    }))
  }

  function setCorrectOption(index) {
    setForm((previous) => ({
      ...previous,
      options: previous.options.map((option, i) => ({
        ...option,
        correct: i === index,
      })),
    }))
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setError('')
    setSuccess('')

    if (form.options.some((option) => !option.optionText.trim())) {
      setError('All four options are required.')
      return
    }

    if (!form.options.some((option) => option.correct)) {
      setError('Select exactly one correct option.')
      return
    }

    try {
      setLoading(true)

      await apiRequest('/questions', {
        method: 'POST',
        body: JSON.stringify({
          questionText: form.questionText.trim(),
          difficulty: form.difficulty,
          marks: Number(form.marks),
          options: form.options.map((option) => ({
            optionText: option.optionText.trim(),
            correct: Boolean(option.correct),
          })),
        }),
      })

      setSuccess('Question created successfully!')
      setForm({
        ...emptyForm,
        options: emptyForm.options.map((option) => ({ ...option })),
      })
      setShowForm(false)
      await loadQuestions()
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="question-bank-page">
      <header className="qb-header">
        <button onClick={() => navigate('/teacher')}>
          <ArrowLeft size={18} /> Back to Dashboard
        </button>
        <strong>AssessIQ</strong>
      </header>

      <main className="qb-content">
        <div className="qb-heading">
          <div>
            <h1>Question Bank</h1>
            <p>Create and manage assessment questions.</p>
          </div>

          <button
            className="qb-add-btn"
            onClick={() => setShowForm(!showForm)}
          >
            <Plus size={18} />
            {showForm ? 'Close Form' : 'Add Question'}
          </button>
        </div>

        {error && <div className="qb-error">{error}</div>}
        {success && <div className="qb-success">{success}</div>}

        {showForm && (
          <form className="qb-form" onSubmit={handleSubmit}>
            <h2>Create New Question</h2>

            <label>Question Text</label>
            <textarea
              required
              rows={3}
              value={form.questionText}
              onChange={(e) =>
                setForm({ ...form, questionText: e.target.value })
              }
              placeholder="Enter your question..."
            />

            <div className="qb-form-row">
              <div>
                <label>Difficulty</label>
                <select
                  value={form.difficulty}
                  onChange={(e) =>
                    setForm({ ...form, difficulty: e.target.value })
                  }
                >
                  <option value="EASY">Easy</option>
                  <option value="MEDIUM">Medium</option>
                  <option value="HARD">Hard</option>
                </select>
              </div>

              <div>
                <label>Marks</label>
                <input
                  type="number"
                  min="1"
                  required
                  value={form.marks}
                  onChange={(e) =>
                    setForm({ ...form, marks: e.target.value })
                  }
                />
              </div>
            </div>

            <h3>Answer Options</h3>
            <p>Select the radio button beside the correct answer.</p>

            {form.options.map((option, index) => (
              <div className="qb-option-row" key={index}>
                <input
                  type="radio"
                  name="correctOption"
                  checked={option.correct}
                  onChange={() => setCorrectOption(index)}
                />

                <input
                  type="text"
                  required
                  placeholder={`Option ${index + 1}`}
                  value={option.optionText}
                  onChange={(e) => updateOption(index, e.target.value)}
                />
              </div>
            ))}

            <button
              className="qb-save-btn"
              type="submit"
              disabled={loading}
            >
              {loading ? 'Saving...' : 'Save Question'}
            </button>
          </form>
        )}

        <section className="qb-list">
          <div className="qb-list-heading">
            <BookOpen size={21} />
            <h2>All Questions ({filteredQuestions.length})</h2>
          </div>

          <div className="qb-filters">
            <div className="qb-search">
              <Search size={16} />
              <input
                type="search"
                placeholder="Search questions..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </div>
            <select
              value={difficultyFilter}
              onChange={(e) => setDifficultyFilter(e.target.value)}
            >
              <option value="ALL">All difficulties</option>
              <option value="EASY">Easy</option>
              <option value="MEDIUM">Medium</option>
              <option value="HARD">Hard</option>
            </select>
          </div>

          {filteredQuestions.length === 0 ? (
            <p>No questions found.</p>
          ) : (
            <div className="qb-grid">
              {filteredQuestions.map((question) => (
                <article className="qb-card" key={question.id}>
                  <div className="qb-card-top">
                    <span>Question #{question.id}</span>
                    <span
                      className={`qb-difficulty ${question.difficulty?.toLowerCase()}`}
                    >
                      {question.difficulty}
                    </span>
                  </div>

                  <h3>{question.questionText}</h3>

                  <ul className="qb-option-list">
                    {(question.options || []).map((option) => (
                      <li
                        key={option.id}
                        className={option.correct ? 'qb-correct' : ''}
                      >
                        {option.optionText}
                        {option.correct ? ' ✓' : ''}
                      </li>
                    ))}
                  </ul>

                  <div className="qb-card-footer">
                    <span>{question.marks} marks</span>
                    <span>{question.options?.length ?? 0} options</span>
                  </div>
                </article>
              ))}
            </div>
          )}
        </section>
      </main>
    </div>
  )
}
