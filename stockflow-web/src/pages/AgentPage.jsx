import * as React from 'react';
import Stack from '@mui/material/Stack';
import Paper from '@mui/material/Paper';
import IconButton from '@mui/material/IconButton';
import TextField from '@mui/material/TextField';
import Button from '@mui/material/Button';
import Tooltip from '@mui/material/Tooltip';
import Typography from '@mui/material/Typography';
import Divider from '@mui/material/Divider';
import CircularProgress from '@mui/material/CircularProgress';
import SendIcon from '@mui/icons-material/Send';
import DeleteSweepIcon from '@mui/icons-material/DeleteSweep';
import SmartToyIcon from '@mui/icons-material/SmartToy';
import PersonIcon from '@mui/icons-material/Person';

import PageContainer from '../components/PageContainer';
import useNotifications from '../hooks/useNotifications/useNotifications';
import { getConversation, sendMessage, clearConversation } from '../data/agent_server';
import { useTenant } from '../context/TenantContext';

function MessageBubble({ role, content, createdAt }) {
    const isUser = role === 'user';
    return (
        <Stack direction="row" justifyContent={isUser ? 'flex-end' : 'flex-start'} sx={{ width: '100%' }}>
            <Paper
                elevation={0}
                sx={{
                    maxWidth: '76%',
                    px: 2,
                    py: 1.25,
                    borderRadius: 2,
                    bgcolor: (theme) =>
                        isUser
                            ? (theme.vars || theme).palette.primary.main
                            : (theme.vars || theme).palette.action.selected,
                    color: isUser ? 'primary.contrastText' : 'text.primary',
                    overflowWrap: 'anywhere',
                    wordBreak: 'break-word',
                }}
            >
                <Stack direction="row" spacing={1} alignItems="center" sx={{ mb: 0.5 }}>
                    {isUser ? <PersonIcon fontSize="small" /> : <SmartToyIcon fontSize="small" />}
                    <Typography variant="caption" sx={{ opacity: 0.8 }}>
                        {createdAt ? new Date(createdAt).toLocaleString() : ''}
                    </Typography>
                </Stack>
                <Typography
                    variant="body1"
                    sx={{
                        whiteSpace: 'pre-wrap',
                        overflowWrap: 'anywhere',
                        wordBreak: 'break-word',
                        hyphens: 'auto',
                    }}
                >
                    {content}
                </Typography>
            </Paper>
        </Stack>
    );
}

export default function AgentPage() {
    const notifications = useNotifications();
    const { tenantId } = useTenant();

    const [messages, setMessages] = React.useState([]);
    const [input, setInput] = React.useState('');
    const [isSending, setIsSending] = React.useState(false);
    const [isLoading, setIsLoading] = React.useState(true);

    const listRef = React.useRef(null);

    const loadHistory = React.useCallback(async () => {
        if (!tenantId) return;
        setIsLoading(true);
        try {
            const items = await getConversation(tenantId);
            setMessages(items || []);
        } catch (e) {
            notifications.show(`Load conversation failed: ${e.message}`, {
                severity: 'error',
                autoHideDuration: 3000,
            });
            setMessages([]);
        } finally {
            setIsLoading(false);
        }
    }, [tenantId, notifications]);

    React.useEffect(() => {
        setMessages([]);
        setInput('');
        loadHistory();
    }, [tenantId, loadHistory]);

    React.useEffect(() => {
        const el = listRef.current;
        if (el) el.scrollTo({ top: el.scrollHeight, behavior: 'smooth' });
    }, [messages]);

    const handleSend = React.useCallback(async () => {
        const text = input.trim();
        if (!text || isSending || !tenantId) return;

        const optimistic = {
            id: (messages.at(-1)?.id || 0) + 1,
            role: 'user',
            content: text,
            createdAt: new Date().toISOString(),
        };
        setMessages((prev) => [...prev, optimistic]);
        setInput('');
        setIsSending(true);

        try {
            await sendMessage(tenantId, text);
            await loadHistory();
        } catch (e) {
            notifications.show(`Send failed: ${e.message}`, { severity: 'error', autoHideDuration: 3000 });
            await loadHistory();
        } finally {
            setIsSending(false);
        }
    }, [tenantId, input, isSending, messages, notifications, loadHistory]);

    const handleKeyDown = React.useCallback(
        (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                handleSend();
            }
        },
        [handleSend]
    );

    const handleClear = React.useCallback(async () => {
        if (!tenantId) return;
        try {
            await clearConversation(tenantId);
            await loadHistory();
            notifications.show('Conversation cleared.', {
                severity: 'success',
                autoHideDuration: 2000,
            });
        } catch (e) {
            notifications.show(`Clear failed: ${e.message}`, {
                severity: 'error',
                autoHideDuration: 3000,
            });
        }
    }, [tenantId, notifications, loadHistory]);

    const pageTitle = 'Agent';

    return (
        <PageContainer
            key={tenantId}
            title={pageTitle}
            breadcrumbs={[{ title: 'Agent' }]}
            actions={
                <Tooltip title="Clear conversation">
                    <span>
                        <IconButton onClick={handleClear} size="small">
                            <DeleteSweepIcon />
                        </IconButton>
                    </span>
                </Tooltip>
            }
        >
            <Stack sx={{ flex: 1, width: '100%', minHeight: 0 }}>
                <Paper
                    ref={listRef}
                    variant="outlined"
                    sx={{ flex: 1, minHeight: 0, p: 2, overflowY: 'auto', borderRadius: 2 }}
                >
                    {isLoading ? (
                        <Stack direction="row" spacing={1} alignItems="center">
                            <CircularProgress size={18} />
                            <Typography variant="body2" color="text.secondary">
                                Loading…
                            </Typography>
                        </Stack>
                    ) : (
                        <Stack spacing={1.5}>
                            {messages.map((m) => (
                                <MessageBubble
                                    key={m.id ?? `${m.role}-${m.createdAt}`}
                                    role={m.role}
                                    content={m.content}
                                    createdAt={m.createdAt}
                                />
                            ))}
                            {isSending && (
                                <Stack direction="row" spacing={1} alignItems="center">
                                    <CircularProgress size={18} />
                                    <Typography variant="body2" color="text.secondary">
                                        Agent is typing…
                                    </Typography>
                                </Stack>
                            )}
                        </Stack>
                    )}
                </Paper>

                <Divider sx={{ my: 1.5 }} />

                <Stack
                    direction="row"
                    spacing={1}
                    alignItems="stretch"
                    sx={{ position: 'sticky', bottom: 0, pt: 1.5, pb: 2 }}
                >
                    <TextField
                        value={input}
                        onChange={(e) => setInput(e.target.value)}
                        onKeyDown={handleKeyDown}
                        placeholder="Type your message… (Enter to send, Shift+Enter for newline)"
                        fullWidth
                        multiline
                        minRows={1}
                        maxRows={8}
                        sx={{ '& .MuiInputBase-root': { alignItems: 'center' } }}
                    />
                    <Button
                        onClick={handleSend}
                        variant="outlined"
                        color="primary"
                        disableElevation
                        endIcon={<SendIcon />}
                        disabled={!input.trim() || isSending}
                        sx={{ px: 3, backgroundImage: 'none', textTransform: 'none' }}
                    >
                        Send
                    </Button>
                </Stack>
            </Stack>
        </PageContainer>
    );
}




